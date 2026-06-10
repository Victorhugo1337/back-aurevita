package com.aurevita.api.modules.movement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MovementRequest {

    @NotNull(message = "Produto é obrigatório")
    private Long idProduct;

    private Long idOrder;

    @NotBlank(message = "Tipo é obrigatório")
    private String type;

    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private BigDecimal quantity;

    private String group;
    private String observation;
}
