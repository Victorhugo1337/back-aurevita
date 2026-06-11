package com.aurevita.api.modules.auth.dto;

import com.aurevita.api.modules.user.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileResponse {

    private Long userId;
    private String email;
    private String name;
    private String role;
    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idRepresentant;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getType())
                .idSeniorDirector(user.getIdSeniorDirector())
                .idDirector(user.getIdDirector())
                .idDistributor(user.getIdDistributor())
                .idRepresentant(user.getIdRepresentant())
                .build();
    }
}
