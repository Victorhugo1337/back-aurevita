package com.aurevita.api.modules.product.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private String brand;
    private String category;
    private String unit;
    private Boolean active;
    private BigDecimal price;
    private String priceLevel;
    private String priceLevelLabel;
    private List<ProductPriceResponse> prices;
    private List<ProductImageResponse> images;
}
