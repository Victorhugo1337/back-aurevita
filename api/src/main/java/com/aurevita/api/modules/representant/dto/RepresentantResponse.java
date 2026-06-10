package com.aurevita.api.modules.representant.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RepresentantResponse {

    private Long id;
    private Long idUser;
    private Long idDistributor;
    private String name;
    private String cpf;
    private String phone;
    private String email;
}
