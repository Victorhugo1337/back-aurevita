package com.aurevita.api.modules.user.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String type;
    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idRepresentant;
    private LocalDateTime createdAt;
}
