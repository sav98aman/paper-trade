package com.papertrade.entity;

import com.papertrade.domain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "instruments",
    indexes = {
        @Index(name = "idx_tradingsymbol", columnList = "tradingsymbol"),
        @Index(name = "idx_instrument_token", columnList = "instrumentToken", unique = true)
    })
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(of = "instrumentToken")
public class Instrument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String instrumentToken;
    @Column(nullable = false)               private String tradingsymbol;
    private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Exchange exchange;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Segment segment;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ProductType productType;
    @Column(nullable = false, precision = 15, scale = 2)   private BigDecimal lotSize;
    @Column(nullable = false, precision = 10, scale = 4)   private BigDecimal tickSize;
    private LocalDate expiry;
    @Column(precision = 15, scale = 2) private BigDecimal strike;
    @Enumerated(EnumType.STRING)       private OptionType optionType;
    @Column(precision = 15, scale = 2) private BigDecimal seedPrice;
}
