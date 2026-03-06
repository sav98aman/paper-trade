package com.papertrade.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "user_accounts")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String username;
    @Column(nullable = false)               private String passwordHash;
    @Column(nullable = false, precision = 20, scale = 2) private BigDecimal cashBalance;
    @Column(nullable = false, precision = 20, scale = 2) private BigDecimal usedMargin;
    @Column(nullable = false, precision = 20, scale = 2) private BigDecimal availableMargin;
    @Column(nullable = false, precision = 20, scale = 2) private BigDecimal equity;
    @Column(nullable = false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist  public void prePersist() { this.createdAt = LocalDateTime.now(); }
    @PreUpdate   public void preUpdate()  { this.updatedAt = LocalDateTime.now(); }
}
