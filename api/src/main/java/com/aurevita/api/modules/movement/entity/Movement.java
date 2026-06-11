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

    /** IN | OUT */
    @Column(nullable = false, length = 5)
    private String type;

    @Column(nullable = false, precision = 18, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Long idProduct;

    private Long idRepresentant;

    @Column(nullable = false)
    private Long idDistributor;

    @Column(name = "[group]", nullable = false, length = 20)
    private String group;

    @Column(nullable = false, length = 400)
    private String description;

    @Builder.Default
    private Boolean manual = false;
}
