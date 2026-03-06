package com.papertrade.domain.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Quote {
    private String tradingsymbol;
    private String instrumentToken;
    private BigDecimal ltp;
    private BigDecimal bid;
    private BigDecimal ask;
    private BigDecimal open;
    private BigDecimal high;
    private BigDecimal low;
    private BigDecimal close;
    private Long volume;
    private Long lastTradeQty;
    private Long oi;
    private Long oiChange;
    private LocalDateTime timestamp;
}
