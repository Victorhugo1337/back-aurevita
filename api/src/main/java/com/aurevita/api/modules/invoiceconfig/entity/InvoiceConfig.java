package com.aurevita.api.modules.invoiceconfig.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "invoice_config")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer volume;

    @Column(nullable = false)
    private Integer netWeight;

    @Column(nullable = false)
    private Integer grossWeight;

    @Column(nullable = false)
    private Integer quantity;
}
