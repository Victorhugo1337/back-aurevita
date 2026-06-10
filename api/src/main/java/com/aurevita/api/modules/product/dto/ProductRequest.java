package com.aurevita.api.modules.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private String description;
    private String sku;
    private String brand;
    private String category;
    private String unit;
}
