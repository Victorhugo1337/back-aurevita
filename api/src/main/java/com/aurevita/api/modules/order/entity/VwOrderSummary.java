package com.aurevita.api.modules.order.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "vw_order_summary")
@Getter
public class VwOrderSummary {

    @Id
    private Long orderId;

    private LocalDateTime createdAt;
    private Integer status;
    private String statusLabel;
    private String origemNivel;
    private String aprovacaoPendente;
    private Boolean paid;
    private Boolean send;
    private BigDecimal total;
    private Long branchId;
    private String branchName;
    private String branchState;
    private String origemNome;
    private Integer qtdItens;
    private BigDecimal totalCalculado;
}
