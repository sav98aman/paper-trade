package com.papertrade.repository;
import com.papertrade.domain.enums.OrderStatus;
import com.papertrade.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUsernameOrderByOrderTimestampDesc(String username);
    List<Order> findByUsernameAndStatus(String username, OrderStatus status);
    List<Order> findByStatusIn(List<OrderStatus> statuses);
}
