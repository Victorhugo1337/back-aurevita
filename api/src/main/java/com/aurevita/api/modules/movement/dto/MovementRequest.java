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

    @NotNull(message = "Distribuidor é obrigatório")
    private Long idDistributor;

    private Long idRepresentant;

    /** IN | OUT */
    @NotBlank(message = "Tipo é obrigatório")
    private String type;

    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private BigDecimal quantity;

    @NotNull(message = "Preço é obrigatório")
    @Positive(message = "Preço deve ser positivo")
    private BigDecimal price;

    @NotBlank(message = "Grupo é obrigatório")
    private String group;

    private String description;
}
