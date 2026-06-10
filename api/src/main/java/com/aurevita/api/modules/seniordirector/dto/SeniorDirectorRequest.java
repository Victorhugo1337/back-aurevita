package com.aurevita.api.modules.seniordirector.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeniorDirectorRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private Long idUser;
    private String cpf;
    private String phone;
    private String email;
}
