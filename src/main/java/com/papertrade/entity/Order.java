package com.papertrade.entity;

import com.papertrade.domain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "orders",
    indexes = {
        @Index(name = "idx_order_user",   columnList = "username"),
        @Index(name = "idx_order_symbol", columnList = "tradingsymbol"),
        @Index(name = "idx_order_status", columnList = "status")
    })
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(of = "orderId")
public class Order {
    @Id @Column(nullable = false) private String orderId;
    @Column(nullable = false) private String username;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Variety variety;
    @Column(nullable = false) private String tradingsymbol;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Exchange exchange;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransactionType transactionType;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Product product;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private OrderType orderType;
    @Column(nullable = false, precision = 15, scale = 2) private BigDecimal quantity;
    @Column(precision = 15, scale = 2) private BigDecimal price;
    @Column(precision = 15, scale = 2) private BigDecimal triggerPrice;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private OrderStatus status;
    @Column(precision = 15, scale = 2) @Builder.Default private BigDecimal filledQuantity = BigDecimal.ZERO;
    @Column(precision = 15, scale = 2) @Builder.Default private BigDecimal averagePrice   = BigDecimal.ZERO;
    @Column(nullable = false) private LocalDateTime orderTimestamp;
    private LocalDateTime exchangeTimestamp;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Validity validity;
    @Column(length = 500) private String statusMessage;
    @PrePersist public void prePersist() { if (orderTimestamp == null) orderTimestamp = LocalDateTime.now(); }
}
