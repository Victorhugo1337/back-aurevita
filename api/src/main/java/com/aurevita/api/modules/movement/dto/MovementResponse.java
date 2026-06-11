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
    private String productName;
    private Long idRepresentant;
    private Long idDistributor;
    private String type;
    private BigDecimal quantity;
    private BigDecimal price;
    private String group;
    private String description;
    private Boolean manual;
    private LocalDateTime createdAt;
}
