package com.papertrade.entity;

import com.papertrade.domain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "positions",
    uniqueConstraints = @UniqueConstraint(name = "uq_position", columnNames = {"username","tradingsymbol","product"}),
    indexes = {
        @Index(name = "idx_position_user",   columnList = "username"),
        @Index(name = "idx_position_symbol", columnList = "tradingsymbol")
    })
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Position {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String username;
    @Column(nullable = false) private String tradingsymbol;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Product product;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Exchange exchange;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal buyQuantity    = BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal buyAveragePrice= BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal sellQuantity   = BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal sellAveragePrice=BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal netQuantity    = BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal averagePrice   = BigDecimal.ZERO;
    @Column(nullable = false, precision = 20, scale = 2) @Builder.Default private BigDecimal realizedPnl    = BigDecimal.ZERO;
    @Column(nullable = false, precision = 20, scale = 2) @Builder.Default private BigDecimal unrealizedPnl  = BigDecimal.ZERO;
    @Column(nullable = false, precision = 20, scale = 2) @Builder.Default private BigDecimal pnl            = BigDecimal.ZERO;
    @Column(nullable = false, precision = 20, scale = 2) @Builder.Default private BigDecimal marginUsed     = BigDecimal.ZERO;
    @Column(nullable = false, precision = 15, scale = 2) @Builder.Default private BigDecimal lotSize        = BigDecimal.ONE;
    @Column(nullable = false) private LocalDateTime lastUpdated;
    @PrePersist @PreUpdate public void preUpdate() { this.lastUpdated = LocalDateTime.now(); }
}
