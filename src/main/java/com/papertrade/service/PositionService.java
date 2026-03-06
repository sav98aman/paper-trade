package com.papertrade.service;

import com.papertrade.domain.enums.Product;
import com.papertrade.domain.enums.TransactionType;
import com.papertrade.entity.Position;
import com.papertrade.entity.Trade;
import com.papertrade.repository.PositionRepository;
import com.papertrade.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j @Service @RequiredArgsConstructor
public class PositionService {

    private final PositionRepository positionRepository;
    private final UserAccountRepository userAccountRepository;

    @Transactional
    public void applyTrade(Trade trade, BigDecimal lotSize, Product product) {
        Position pos = positionRepository
            .findByUsernameAndTradingsymbolAndProduct(trade.getUsername(), trade.getTradingsymbol(), product)
            .orElseGet(() -> Position.builder()
                .username(trade.getUsername()).tradingsymbol(trade.getTradingsymbol())
                .product(product).exchange(trade.getExchange()).lotSize(lotSize).build());

        boolean isBuy = trade.getTransactionType() == TransactionType.BUY;
        BigDecimal qty = trade.getQuantity(), price = trade.getAveragePrice();

        if (isBuy) {
            BigDecimal totalCost = pos.getBuyAveragePrice().multiply(pos.getBuyQuantity()).add(price.multiply(qty));
            BigDecimal newQty    = pos.getBuyQuantity().add(qty);
            pos.setBuyQuantity(newQty);
            pos.setBuyAveragePrice(newQty.compareTo(BigDecimal.ZERO)>0 ? totalCost.divide(newQty,4,RoundingMode.HALF_UP) : BigDecimal.ZERO);
        } else {
            BigDecimal realized = price.subtract(pos.getAveragePrice()).multiply(qty)
                .multiply(product==Product.CNC ? BigDecimal.ONE : lotSize).setScale(2,RoundingMode.HALF_UP);
            pos.setRealizedPnl(pos.getRealizedPnl().add(realized));
            BigDecimal totalCost = pos.getSellAveragePrice().multiply(pos.getSellQuantity()).add(price.multiply(qty));
            BigDecimal newQty    = pos.getSellQuantity().add(qty);
            pos.setSellQuantity(newQty);
            pos.setSellAveragePrice(newQty.compareTo(BigDecimal.ZERO)>0 ? totalCost.divide(newQty,4,RoundingMode.HALF_UP) : BigDecimal.ZERO);
        }

        BigDecimal netQty = pos.getBuyQuantity().subtract(pos.getSellQuantity());
        pos.setNetQuantity(netQty);
        pos.setAveragePrice(netQty.compareTo(BigDecimal.ZERO)>0 ? pos.getBuyAveragePrice() :
                            netQty.compareTo(BigDecimal.ZERO)<0 ? pos.getSellAveragePrice() : BigDecimal.ZERO);
        pos.setPnl(pos.getRealizedPnl().add(pos.getUnrealizedPnl()));
        positionRepository.save(pos);
    }

    @Transactional
    public void updateMtmForSymbol(String tradingsymbol, BigDecimal ltp) {
        List<Position> positions = positionRepository.findByTradingsymbol(tradingsymbol);
        for (Position pos : positions) {
            if (pos.getNetQuantity().compareTo(BigDecimal.ZERO)==0) {
                pos.setUnrealizedPnl(BigDecimal.ZERO);
            } else {
                BigDecimal mult = pos.getProduct()==Product.CNC ? BigDecimal.ONE : pos.getLotSize();
                BigDecimal upnl = ltp.subtract(pos.getAveragePrice()).multiply(pos.getNetQuantity()).multiply(mult).setScale(2,RoundingMode.HALF_UP);
                pos.setUnrealizedPnl(upnl);
            }
            pos.setPnl(pos.getRealizedPnl().add(pos.getUnrealizedPnl()));
            positionRepository.save(pos);
        }
        positions.stream().map(Position::getUsername).distinct().forEach(this::refreshEquity);
    }

    @Transactional
    public void refreshEquity(String username) {
        userAccountRepository.findByUsername(username).ifPresent(account -> {
            BigDecimal totalUpnl = positionRepository.findByUsername(username).stream()
                .map(Position::getUnrealizedPnl).reduce(BigDecimal.ZERO,BigDecimal::add);
            account.setEquity(account.getCashBalance().add(totalUpnl));
            userAccountRepository.save(account);
        });
    }

    public List<Position> getPositions(String username) { return positionRepository.findByUsername(username); }
}
