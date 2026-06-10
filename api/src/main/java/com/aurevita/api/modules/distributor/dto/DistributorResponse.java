package com.aurevita.api.modules.distributor.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DistributorResponse {

    private Long id;
    private Long idUser;
    private Long idDirector;
    private Long idBranch;
    private String name;
    private String cpf;
    private String cnpj;
    private String phone;
    private String email;
    private String region;
}
