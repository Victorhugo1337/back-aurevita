package com.aurevita.api.modules.order.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class OrderSummaryResponse {

    private Long orderId;
    private LocalDateTime createdAt;
    private Long idBranch;
    private String branchName;
    private Long idRepresentant;
    private String representantName;
    private Long idDistributor;
    private String distributorName;
    private BigDecimal total;
    private String status;
    private LocalDateTime pendingAt;
    private LocalDateTime approvedAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private Double leadTimeHoras;
}
