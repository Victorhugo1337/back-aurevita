package com.aurevita.api.modules.movement.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Table(name = "movements")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idProduct;

    private Long idOrder;

    /** ENTRADA | SAIDA | AJUSTE */
    @Column(nullable = false)
    private String type;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    /** "group" é palavra reservada no SQL Server — escape com colchetes */
    @Column(name = "[group]")
    private String group;

    private String observation;
}
