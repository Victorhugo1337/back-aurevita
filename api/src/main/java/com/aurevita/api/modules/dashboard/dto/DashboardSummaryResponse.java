package com.aurevita.api.modules.dashboard.dto;

import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.order.dto.OrderSummaryResponse;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class DashboardSummaryResponse {

    private long totalOrders;
    private long pendingOrders;
    private long approvedOrders;
    private long sentOrders;
    private long deliveredOrders;
    private BigDecimal revenue;
    private long totalClients;
    private List<TopProductResponse> topProducts;
    private List<OrderSummaryResponse> recentOrders;
    private List<MovementResponse> recentMovements;
}
