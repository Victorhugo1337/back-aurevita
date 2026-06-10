package com.aurevita.api.modules.distributor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DistributorRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private Long idUser;
    private Long idDirector;
    private Long idBranch;
    private String cpf;
    private String cnpj;
    private String phone;
    private String email;
    private String region;
}
