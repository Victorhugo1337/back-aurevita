package com.aurevita.api.modules.director.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DirectorRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private Long idUser;
    private Long idSeniorDirector;
    private String cpf;
    private String phone;
    private String email;
}
