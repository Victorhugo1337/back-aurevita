package com.aurevita.api.modules.product.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductImageResponse {

    private Long id;
    private Long idProduct;
    private String objectKey;
    private String url;
    private Integer displayOrder;
}
