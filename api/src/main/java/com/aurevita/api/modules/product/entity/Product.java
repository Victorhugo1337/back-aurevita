package com.aurevita.api.modules.product.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(unique = true)
    private String code;

    private BigDecimal contribuitionMargin;
    private BigDecimal cost;
    private BigDecimal directorPrice;
    private BigDecimal distributorPrice;
    private BigDecimal representantPrice;
    private BigDecimal seniorPrice;
    private BigDecimal variableExpense;
    private BigDecimal weight;
    private BigDecimal discount;
}
