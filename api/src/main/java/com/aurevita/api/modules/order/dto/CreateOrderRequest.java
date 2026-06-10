package com.aurevita.api.modules.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    @NotNull(message = "Filial é obrigatória")
    private Long idBranch;

    @NotNull(message = "Representante é obrigatório")
    private Long idRepresentant;

    @NotNull(message = "Distribuidor é obrigatório")
    private Long idDistributor;

    private Long idDirector;
    private Long idSeniorDirector;
    private String typeApprove;

    @NotEmpty(message = "Pedido deve ter ao menos um item")
    @Valid
    private List<OrderItemRequest> items;
}
