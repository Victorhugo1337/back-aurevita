package com.aurevita.api.modules.movement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_balances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long idProduct;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    private LocalDateTime updatedAt;
}
