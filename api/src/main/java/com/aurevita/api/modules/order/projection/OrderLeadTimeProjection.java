package com.aurevita.api.modules.order.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface OrderLeadTimeProjection {

    Long getOrderId();
    LocalDateTime getCreatedAt();
    Long getIdBranch();
    BigDecimal getTotal();
    String getStatus();
    LocalDateTime getPendingAt();
    LocalDateTime getApprovedAt();
    Double getLeadTimeHoras();
}
