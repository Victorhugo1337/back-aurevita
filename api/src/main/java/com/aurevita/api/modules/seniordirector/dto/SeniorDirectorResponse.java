package com.aurevita.api.modules.seniordirector.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SeniorDirectorResponse {

    private Long id;
    private Long idUser;
    private String name;
    private String cpf;
    private String phone;
    private String email;
}
