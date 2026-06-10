package com.aurevita.api.modules.product.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductPriceResponse {

    private Long id;
    private Long idProduct;
    private String type;
    private BigDecimal price;
}
