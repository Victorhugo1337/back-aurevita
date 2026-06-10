package com.aurevita.api.modules.order.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class OrderResponse {

    private Long id;
    private Long idBranch;
    private Long idRepresentant;
    private Long idDistributor;
    private Long idDirector;
    private Long idSeniorDirector;
    private String status;
    private String typeApprove;
    private Boolean send;
    private Boolean paid;
    private BigDecimal total;
    private LocalDateTime createdAt;
    private LocalDateTime pendingAt;
    private LocalDateTime approvedAt;
}
