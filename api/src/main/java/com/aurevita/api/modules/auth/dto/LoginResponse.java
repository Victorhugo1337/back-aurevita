package com.aurevita.api.modules.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private String token;
    private String type;
    private Long userId;
    private String email;
    private String name;
    private String role;
    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idRepresentant;
    private long expiresIn;
}
