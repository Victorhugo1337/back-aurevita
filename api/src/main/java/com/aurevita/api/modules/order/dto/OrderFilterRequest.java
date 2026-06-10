package com.aurevita.api.modules.order.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class OrderFilterRequest {

    private String status;
    private Long idBranch;
    private Long idRepresentant;
    private Long idDistributor;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
    private int page = 0;
    private int size = 20;
}
