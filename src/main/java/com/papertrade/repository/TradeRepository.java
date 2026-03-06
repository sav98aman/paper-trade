package com.papertrade.repository;
import com.papertrade.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TradeRepository extends JpaRepository<Trade, String> {
    List<Trade> findByUsernameOrderByFillTimestampDesc(String username);
    List<Trade> findByOrderId(String orderId);
}
