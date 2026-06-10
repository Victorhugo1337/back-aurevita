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

    private Long idBranch;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String settings;

    private String companyName;
    private String cnpj;
    private String address;
    private String serie;
    private Integer nextNumber;
    private String environment;
}
