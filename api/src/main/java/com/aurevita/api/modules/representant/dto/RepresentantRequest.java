package com.aurevita.api.modules.representant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RepresentantRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private Long idUser;
    private Long idDistributor;
    private String cpf;
    private String phone;
    private String email;
}
