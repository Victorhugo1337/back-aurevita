package com.aurevita.api.modules.invoiceconfig.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InvoiceConfigResponse {

    private Long id;
    private Integer volume;
    private Integer netWeight;
    private Integer grossWeight;
    private Integer quantity;
}
