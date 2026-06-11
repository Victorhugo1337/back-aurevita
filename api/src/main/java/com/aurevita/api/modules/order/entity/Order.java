package com.aurevita.api.modules.order.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Table(name = "[orders]")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idBranch;
    private Long idRepresentant;
    private Long idDistributor;
    private Long idDirector;
    private Long idSeniorDirector;

    /** 0=RASCUNHO 1=PENDENTE 2=APROVADO 3=REPROVADO 4=ENVIADO 5=ENTREGUE 6=CANCELADO */
    @Column(nullable = false)
    private Integer status;

    private String typeApprove;
    private String typeRequired;

    @Builder.Default
    private Boolean send = false;

    @Builder.Default
    private Boolean paid = false;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;
}
