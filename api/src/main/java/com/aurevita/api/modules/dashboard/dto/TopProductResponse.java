package com.aurevita.api.modules.dashboard.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TopProductResponse {

    private Long productId;
    private String name;
    private BigDecimal quantitySold;
    private BigDecimal revenue;
}
