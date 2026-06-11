package com.aurevita.api.modules.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    private Long idBranch;
    private Long idRepresentant;
    private Long idDistributor;
    private Long idDirector;
    private Long idSeniorDirector;

    /** REPRESENTANT | DISTRIBUTOR | DIRECTOR | SENIOR | AUTO (deriva do JWT) */
    private String typeApprove;

    @NotEmpty(message = "Pedido deve ter ao menos um item")
    @Valid
    private List<OrderItemRequest> items;
}
