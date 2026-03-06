package com.papertrade.feeder;

import com.papertrade.config.FeederProperties;
import com.papertrade.domain.model.Quote;
import com.papertrade.repository.InstrumentRepository;
import com.papertrade.service.MarketDataService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j @Component @RequiredArgsConstructor
@ConditionalOnProperty(prefix="paper-trading.feeder",name="enabled",havingValue="true",matchIfMissing=true)
public class DummyMarketDataFeeder implements MarketDataFeeder {

    private final MarketDataService marketDataService;
    private final InstrumentRepository instrumentRepository;
    private final FeederProperties feederProperties;

    private final Random random = new Random();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final Map<String, PriceState> priceStates = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        instrumentRepository.findAll().forEach(inst -> {
            BigDecimal seed = inst.getSeedPrice() != null ? inst.getSeedPrice() : BigDecimal.valueOf(100);
            priceStates.put(inst.getTradingsymbol(),
                new PriceState(inst.getTradingsymbol(), inst.getInstrumentToken(),
                    inst.getProductType().name(), seed, inst.getLotSize(), inst.getTickSize()));
        });
        running.set(true);
        log.info("DummyMarketDataFeeder ready – {} instruments", priceStates.size());
    }

    @Scheduled(fixedDelayString = "${paper-trading.feeder.tick-interval-ms:1500}")
    public void generateTick() {
        if (!running.get()) return;
        priceStates.values().forEach(s -> {
            try { marketDataService.update(buildNextQuote(s)); }
            catch (Exception e) { log.error("Tick error {}: {}", s.tradingsymbol, e.getMessage()); }
        });
    }

    private Quote buildNextQuote(PriceState s) {
        double sigma = resolveVolatility(s.productType);
        BigDecimal raw = s.lastPrice.multiply(BigDecimal.valueOf(1.0 + sigma * random.nextGaussian())).setScale(4, RoundingMode.HALF_UP);
        BigDecimal ltp = snapToTick(applyFloor(raw, s), s.tickSize);
        BigDecimal half = ltp.multiply(BigDecimal.valueOf(resolveSpread(s.productType) / 2)).setScale(4, RoundingMode.HALF_UP);
        BigDecimal bid = snapToTick(ltp.subtract(half), s.tickSize);
        BigDecimal ask = snapToTick(ltp.add(half),      s.tickSize);
        if (s.open == null) s.open = ltp;
        s.high = s.high == null ? ltp : s.high.max(ltp);
        s.low  = s.low  == null ? ltp : s.low.min(ltp);
        long vol = resolveVol(s.productType); s.cumulativeVolume += vol;
        boolean isFno = s.productType.equals("FUTURES")||s.productType.equals("OPTIONS")||s.productType.equals("CURRENCY")||s.productType.equals("COMMODITY");
        if (isFno) { if (s.oi==null) s.oi=300_000L; s.oi=Math.max(0L,s.oi+(long)(random.nextGaussian()*200)); }
        s.lastPrice = ltp;
        return Quote.builder().tradingsymbol(s.tradingsymbol).instrumentToken(s.instrumentToken)
            .ltp(ltp).bid(bid).ask(ask).open(s.open).high(s.high).low(s.low)
            .close(s.previousClose!=null?s.previousClose:s.open)
            .volume(s.cumulativeVolume).lastTradeQty(vol).oi(s.oi).oiChange(0L)
            .timestamp(LocalDateTime.now()).build();
    }

    private BigDecimal snapToTick(BigDecimal p, BigDecimal tick) {
        if (tick==null||tick.compareTo(BigDecimal.ZERO)==0) return p.setScale(2,RoundingMode.HALF_UP);
        return p.divide(tick,0,RoundingMode.HALF_UP).multiply(tick).setScale(tick.scale(),RoundingMode.HALF_UP);
    }
    private BigDecimal applyFloor(BigDecimal p, PriceState s) {
        if ("OPTIONS".equalsIgnoreCase(s.productType)) { BigDecimal f=new BigDecimal("0.05"); return p.compareTo(f)<0?f:p; }
        BigDecimal f=s.seedPrice.multiply(BigDecimal.valueOf(0.5)); return p.compareTo(f)<0?f:p;
    }
    private double resolveVolatility(String t) {
        return switch(t.toUpperCase()){case"OPTIONS"->feederProperties.getVolatilityOptions();case"FUTURES"->feederProperties.getVolatilityFutures();case"CURRENCY"->0.0005;case"COMMODITY"->0.003;default->feederProperties.getVolatilityEquity();};
    }
    private double resolveSpread(String t){ return switch(t.toUpperCase()){case"OPTIONS"->0.005;case"CURRENCY"->0.0001;default->0.0003;}; }
    private long resolveVol(String t){ return switch(t.toUpperCase()){case"EQUITY"->500+(long)(random.nextDouble()*7500);case"FUTURES"->100+(long)(random.nextDouble()*2900);case"OPTIONS"->50+(long)(random.nextDouble()*1450);default->200+(long)(random.nextDouble()*800);}; }

    public void resetSession() { priceStates.values().forEach(s->{s.previousClose=s.lastPrice;s.open=null;s.high=null;s.low=null;s.cumulativeVolume=0L;s.oi=null;}); }
    @Override public void start()        { running.set(true);  }
    @Override public void stop()         { running.set(false); }
    @Override public boolean isRunning() { return running.get(); }

    private static class PriceState {
        final String tradingsymbol,instrumentToken,productType;
        final BigDecimal seedPrice,lotSize,tickSize;
        BigDecimal lastPrice,open,high,low,previousClose;
        long cumulativeVolume=0L; Long oi;
        PriceState(String s,String t,String pt,BigDecimal seed,BigDecimal lot,BigDecimal tick){
            tradingsymbol=s;instrumentToken=t;productType=pt;seedPrice=seed;lastPrice=seed;lotSize=lot;tickSize=tick;
        }
    }
}
