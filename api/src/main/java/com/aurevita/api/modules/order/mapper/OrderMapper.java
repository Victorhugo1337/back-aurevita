package com.aurevita.api.modules.order.mapper;

import com.aurevita.api.common.order.OrderStatusHelper;
import com.aurevita.api.modules.order.dto.OrderResponse;
import com.aurevita.api.modules.order.dto.OrderSummaryResponse;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.entity.VwOrderSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = OrderStatusHelper.class)
public interface OrderMapper {

    @Mapping(target = "status", expression = "java(OrderStatusHelper.toApiStatus(order.getStatus()))")
    @Mapping(target = "statusLabel", expression = "java(OrderStatusHelper.toLabel(order.getStatus()))")
    @Mapping(target = "items", ignore = true)
    OrderResponse toResponse(Order order);

    @Mapping(source = "branchId", target = "idBranch")
    @Mapping(source = "origemNome", target = "representantName")
    @Mapping(source = "statusLabel", target = "status")
    @Mapping(target = "idRepresentant", ignore = true)
    @Mapping(target = "idDistributor", ignore = true)
    @Mapping(target = "distributorName", ignore = true)
    @Mapping(target = "pendingAt", ignore = true)
    @Mapping(target = "approvedAt", ignore = true)
    @Mapping(target = "sentAt", ignore = true)
    @Mapping(target = "deliveredAt", ignore = true)
    @Mapping(target = "leadTimeHoras", ignore = true)
    OrderSummaryResponse toSummaryResponse(VwOrderSummary summary);
}
