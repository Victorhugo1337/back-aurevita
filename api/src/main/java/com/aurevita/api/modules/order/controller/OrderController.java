package com.aurevita.api.modules.order.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.order.dto.*;
import com.aurevita.api.modules.order.projection.OrderLeadTimeProjection;
import com.aurevita.api.modules.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Pedidos")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService service;

    @PostMapping("/search")
    @Operation(summary = "Buscar pedidos com filtros (retorna view vw_order_summary)")
    public ApiResponse<PageResponse<OrderSummaryResponse>> search(
            @RequestBody OrderFilterRequest filter) {
        return ApiResponse.ok(PageResponse.from(service.findAll(filter)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    public ApiResponse<OrderResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar pedido via sp_create_order (idempotente)")
    public ApiResponse<OrderResponse> create(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(service.create(request, idempotencyKey), "Pedido criado");
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Aprovar pedido")
    public ApiResponse<OrderResponse> approve(@PathVariable Long id) {
        return ApiResponse.ok(service.approve(id));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Rejeitar pedido")
    public ApiResponse<OrderResponse> reject(@PathVariable Long id) {
        return ApiResponse.ok(service.reject(id));
    }

    @PatchMapping("/{id}/send")
    @Operation(summary = "Enviar pedido")
    public ApiResponse<OrderResponse> send(@PathVariable Long id) {
        return ApiResponse.ok(service.send(id));
    }

    @PatchMapping("/{id}/deliver")
    @Operation(summary = "Confirmar entrega do pedido")
    public ApiResponse<OrderResponse> deliver(@PathVariable Long id) {
        return ApiResponse.ok(service.deliver(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar pedido")
    public ApiResponse<OrderResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok(service.cancel(id));
    }

    @PostMapping("/report/lead-time")
    @Operation(summary = "Relatório de lead-time via fn_orders_by_period")
    public ApiResponse<List<OrderLeadTimeProjection>> leadTimeReport(
            @Valid @RequestBody LeadTimeReportRequest request) {
        return ApiResponse.ok(service.reportByPeriod(request));
    }
}
