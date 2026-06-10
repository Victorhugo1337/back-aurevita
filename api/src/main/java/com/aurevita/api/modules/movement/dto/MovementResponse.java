package com.aurevita.api.modules.movement.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class MovementResponse {

    private Long id;
    private Long idProduct;
    private Long idOrder;
    private String type;
    private BigDecimal quantity;
    private String group;
    private String observation;
    private LocalDateTime createdAt;
}
