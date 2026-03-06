package com.papertrade.repository;
import com.papertrade.domain.enums.Product;
import com.papertrade.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PositionRepository extends JpaRepository<Position, Long> {
    List<Position> findByUsername(String username);
    List<Position> findByTradingsymbol(String tradingsymbol);
    Optional<Position> findByUsernameAndTradingsymbolAndProduct(String username, String tradingsymbol, Product product);
}
