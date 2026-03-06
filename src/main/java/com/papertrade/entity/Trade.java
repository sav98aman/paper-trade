package com.papertrade.entity;

import com.papertrade.domain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "trades",
    indexes = {
        @Index(name = "idx_trade_order",  columnList = "orderId"),
        @Index(name = "idx_trade_user",   columnList = "username"),
        @Index(name = "idx_trade_symbol", columnList = "tradingsymbol")
    })
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(of = "tradeId")
public class Trade {
    @Id @Column(nullable = false) private String tradeId;
    @Column(nullable = false) private String orderId;
    @Column(nullable = false) private String username;
    @Column(nullable = false) private String tradingsymbol;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Exchange exchange;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransactionType transactionType;
    @Column(nullable = false, precision = 15, scale = 2) private BigDecimal quantity;
    @Column(nullable = false, precision = 15, scale = 2) private BigDecimal averagePrice;
    @Column(nullable = false) private LocalDateTime fillTimestamp;
}
