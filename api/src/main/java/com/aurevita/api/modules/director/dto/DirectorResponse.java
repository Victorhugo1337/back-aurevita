package com.aurevita.api.modules.director.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DirectorResponse {

    private Long id;
    private Long idUser;
    private Long idSeniorDirector;
    private String name;
    private String cpf;
    private String phone;
    private String email;
}
