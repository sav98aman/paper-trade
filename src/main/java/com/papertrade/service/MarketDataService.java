package com.papertrade.service;

import com.papertrade.domain.model.Quote;
import com.papertrade.exception.InstrumentNotFoundException;
import com.papertrade.websocket.QuoteBroadcaster;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j @Service @RequiredArgsConstructor
public class MarketDataService {

    private final ConcurrentHashMap<String, Quote> latestQuotes = new ConcurrentHashMap<>();
    private final PositionService positionService;
    private final QuoteBroadcaster quoteBroadcaster;

    public void update(Quote quote) {
        if (quote == null || quote.getTradingsymbol() == null) return;
        latestQuotes.put(quote.getTradingsymbol(), quote);
        positionService.updateMtmForSymbol(quote.getTradingsymbol(), quote.getLtp());
        quoteBroadcaster.broadcast(quote);
        log.debug("Tick {} LTP={}", quote.getTradingsymbol(), quote.getLtp());
    }

    public Optional<Quote> getLatestQuote(String sym) { return Optional.ofNullable(latestQuotes.get(sym)); }

    public BigDecimal getLtp(String sym) {
        return getLatestQuote(sym).map(Quote::getLtp)
            .orElseThrow(()->new InstrumentNotFoundException("No market data: "+sym));
    }

    public Collection<Quote> getAllQuotes() { return latestQuotes.values(); }
}
