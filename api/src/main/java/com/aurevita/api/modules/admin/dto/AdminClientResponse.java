package com.aurevita.api.modules.admin.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdminClientResponse {

    private Long userId;
    private Long hierarchyId;
    private String type;
    private String name;
    private String document;
    private String email;
    private String phone;
    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idBranch;
    private LocalDateTime createdAt;
}
