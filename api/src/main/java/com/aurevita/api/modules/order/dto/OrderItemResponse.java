package com.aurevita.api.modules.order.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OrderItemResponse {

    private Long id;
    private Long idProduct;
    private Long idProductPrice;
    private String productName;
    private String productCode;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}
