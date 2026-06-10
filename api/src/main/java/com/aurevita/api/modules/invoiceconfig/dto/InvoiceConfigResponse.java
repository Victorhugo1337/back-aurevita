package com.aurevita.api.modules.invoiceconfig.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InvoiceConfigResponse {

    private Long id;
    private Long idBranch;
    private String companyName;
    private String cnpj;
    private String address;
    private String serie;
    private Integer nextNumber;
    private String environment;
    private String settings;
}
