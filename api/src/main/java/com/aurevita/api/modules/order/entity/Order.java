package com.aurevita.api.modules.order.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    private Long idUser;

    /**
     * PENDING | APPROVED | REJECTED | SENT | DELIVERED | CANCELLED
     */
    @Column(nullable = false)
    private String status;

    /** Tipo de aprovação exigido */
    private String typeApprove;

    /** Tipo de exigência do pedido */
    private String typeRequired;

    @Builder.Default
    private Boolean send = false;

    @Builder.Default
    private Boolean paid = false;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;

    private LocalDateTime pendingAt;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
}
