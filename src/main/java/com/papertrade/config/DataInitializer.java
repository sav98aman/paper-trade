package com.papertrade.config;

import com.papertrade.domain.enums.*;
import com.papertrade.entity.Instrument;
import com.papertrade.entity.UserAccount;
import com.papertrade.repository.InstrumentRepository;
import com.papertrade.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j @Component @RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final InstrumentRepository instrumentRepository;
    private final UserAccountRepository userAccountRepository;
    private final FeederProperties feederProperties;
    private final PasswordEncoder passwordEncoder;

    private static final LocalDate MAR_EXPIRY = LocalDate.of(2026, 3, 26);
    private static final LocalDate APR_EXPIRY = LocalDate.of(2026, 4, 24);

    @Override
    public void run(ApplicationArguments args) {
        seedInstruments();
        seedDefaultUser();
    }

    private void seedInstruments() {
        if (instrumentRepository.count() > 0) { log.info("Instruments already seeded – skipping"); return; }
        List<Instrument> list = List.of(
            equity("NSE:RELIANCE",  "RELIANCE",  "Reliance Industries Ltd",    "2945.00"),
            equity("NSE:TCS",       "TCS",       "Tata Consultancy Services",  "3850.00"),
            equity("NSE:INFY",      "INFY",      "Infosys Ltd",                "1480.00"),
            equity("NSE:HDFCBANK",  "HDFCBANK",  "HDFC Bank Ltd",              "1620.00"),
            equity("NSE:ICICIBANK", "ICICIBANK", "ICICI Bank Ltd",             "1245.00"),
            equity("NSE:WIPRO",     "WIPRO",     "Wipro Ltd",                  "465.00"),
            equity("NSE:SBIN",      "SBIN",      "State Bank of India",        "785.00"),
            equity("NSE:AXISBANK",  "AXISBANK",  "Axis Bank Ltd",              "1135.00"),
            equity("NSE:BAJFINANCE","BAJFINANCE","Bajaj Finance Ltd",          "7120.00"),
            equity("NSE:TATAMOTORS","TATAMOTORS","Tata Motors Ltd",            "920.00"),
            future("NFO:NIFTY26MARFUT",       "NIFTY26MARFUT",       "NIFTY 50 MAR 2026 FUT",      "50",   "0.05","22450.00",MAR_EXPIRY),
            future("NFO:BANKNIFTY26MARFUT",   "BANKNIFTY26MARFUT",   "BANKNIFTY MAR 2026 FUT",     "15",   "0.05","48200.00",MAR_EXPIRY),
            future("NFO:FINNIFTY26MARFUT",    "FINNIFTY26MARFUT",    "FINNIFTY MAR 2026 FUT",      "40",   "0.05","23100.00",MAR_EXPIRY),
            future("NFO:MIDCPNIFTY26MARFUT",  "MIDCPNIFTY26MARFUT",  "MIDCAP NIFTY MAR 2026 FUT",  "75",   "0.05","12400.00",MAR_EXPIRY),
            future("NFO:RELIANCE26MARFUT",    "RELIANCE26MARFUT",    "RELIANCE MAR 2026 FUT",      "250",  "0.05","2955.00", MAR_EXPIRY),
            future("NFO:TCS26MARFUT",         "TCS26MARFUT",         "TCS MAR 2026 FUT",           "150",  "0.05","3860.00", MAR_EXPIRY),
            option("NFO:NIFTY26MAR22500CE","NIFTY26MAR22500CE","NIFTY 22500 CE MAR 2026","50","0.05","185.00",MAR_EXPIRY,"22500",OptionType.CE),
            option("NFO:NIFTY26MAR22000PE","NIFTY26MAR22000PE","NIFTY 22000 PE MAR 2026","50","0.05","120.00",MAR_EXPIRY,"22000",OptionType.PE),
            option("NFO:NIFTY26MAR21500CE","NIFTY26MAR21500CE","NIFTY 21500 CE MAR 2026","50","0.05","960.00",MAR_EXPIRY,"21500",OptionType.CE),
            option("NFO:NIFTY26MAR21000PE","NIFTY26MAR21000PE","NIFTY 21000 PE MAR 2026","50","0.05","35.00", MAR_EXPIRY,"21000",OptionType.PE),
            option("NFO:BANKNIFTY26MAR49000CE","BANKNIFTY26MAR49000CE","BANKNIFTY 49000 CE MAR 2026","15","0.05","420.00",MAR_EXPIRY,"49000",OptionType.CE),
            option("NFO:BANKNIFTY26MAR47000PE","BANKNIFTY26MAR47000PE","BANKNIFTY 47000 PE MAR 2026","15","0.05","310.00",MAR_EXPIRY,"47000",OptionType.PE),
            option("NFO:BANKNIFTY26APR49500CE","BANKNIFTY26APR49500CE","BANKNIFTY 49500 CE APR 2026","15","0.05","650.00",APR_EXPIRY,"49500",OptionType.CE),
            option("NFO:BANKNIFTY26APR46000PE","BANKNIFTY26APR46000PE","BANKNIFTY 46000 PE APR 2026","15","0.05","480.00",APR_EXPIRY,"46000",OptionType.PE),
            currency("CDS:USDINR26MARFUT","USDINR26MARFUT","USDINR MAR 2026 FUT","1000","0.0025","84.2500",MAR_EXPIRY),
            currency("CDS:EURINR26MARFUT","EURINR26MARFUT","EURINR MAR 2026 FUT","1000","0.0025","91.5000",MAR_EXPIRY),
            currency("CDS:GBPINR26MARFUT","GBPINR26MARFUT","GBPINR MAR 2026 FUT","1000","0.0025","107.2500",MAR_EXPIRY),
            commodity("MCX:GOLD26MARFUT",    "GOLD26MARFUT",    "GOLD MAR 2026 FUT",    "100","1.00","72500.00",MAR_EXPIRY),
            commodity("MCX:SILVER26MARFUT",  "SILVER26MARFUT",  "SILVER MAR 2026 FUT",  "30", "1.00","88500.00",MAR_EXPIRY),
            commodity("MCX:CRUDEOIL26MARFUT","CRUDEOIL26MARFUT","CRUDEOIL MAR 2026 FUT","100","1.00","6450.00", MAR_EXPIRY)
        );
        instrumentRepository.saveAll(list);
        log.info("Seeded {} instruments", list.size());
    }

    private void seedDefaultUser() {
        if (userAccountRepository.findByUsername("demo").isPresent()) { log.info("User 'demo' exists – skipping"); return; }
        BigDecimal bal = feederProperties.getAccount().getDefaultBalance();
        userAccountRepository.save(UserAccount.builder()
            .username("demo").passwordHash(passwordEncoder.encode("demo123"))
            .cashBalance(bal).usedMargin(BigDecimal.ZERO).availableMargin(bal).equity(bal).build());
        log.info("Created demo user (demo / demo123) with balance {}", bal);
    }

    private Instrument equity(String token,String sym,String name,String price){
        return Instrument.builder().instrumentToken(token).tradingsymbol(sym).name(name)
            .exchange(Exchange.NSE).segment(Segment.EQUITY).productType(ProductType.EQUITY)
            .lotSize(BigDecimal.ONE).tickSize(new BigDecimal("0.05")).seedPrice(new BigDecimal(price)).build();
    }
    private Instrument future(String token,String sym,String name,String lot,String tick,String price,LocalDate exp){
        return Instrument.builder().instrumentToken(token).tradingsymbol(sym).name(name)
            .exchange(Exchange.NFO).segment(Segment.FO).productType(ProductType.FUTURES)
            .lotSize(new BigDecimal(lot)).tickSize(new BigDecimal(tick)).seedPrice(new BigDecimal(price)).expiry(exp).build();
    }
    private Instrument option(String token,String sym,String name,String lot,String tick,String price,LocalDate exp,String strike,OptionType ot){
        return Instrument.builder().instrumentToken(token).tradingsymbol(sym).name(name)
            .exchange(Exchange.NFO).segment(Segment.FO).productType(ProductType.OPTIONS)
            .lotSize(new BigDecimal(lot)).tickSize(new BigDecimal(tick)).seedPrice(new BigDecimal(price))
            .expiry(exp).strike(new BigDecimal(strike)).optionType(ot).build();
    }
    private Instrument currency(String token,String sym,String name,String lot,String tick,String price,LocalDate exp){
        return Instrument.builder().instrumentToken(token).tradingsymbol(sym).name(name)
            .exchange(Exchange.CDS).segment(Segment.CURRENCY).productType(ProductType.CURRENCY)
            .lotSize(new BigDecimal(lot)).tickSize(new BigDecimal(tick)).seedPrice(new BigDecimal(price)).expiry(exp).build();
    }
    private Instrument commodity(String token,String sym,String name,String lot,String tick,String price,LocalDate exp){
        return Instrument.builder().instrumentToken(token).tradingsymbol(sym).name(name)
            .exchange(Exchange.MCX).segment(Segment.COMMODITY).productType(ProductType.COMMODITY)
            .lotSize(new BigDecimal(lot)).tickSize(new BigDecimal(tick)).seedPrice(new BigDecimal(price)).expiry(exp).build();
    }
}
