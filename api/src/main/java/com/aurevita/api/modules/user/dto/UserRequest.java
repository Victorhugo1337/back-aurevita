package com.aurevita.api.modules.user.dto;

import com.aurevita.api.common.validation.PasswordPolicy;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
    private String password;

    @NotBlank(message = "Tipo é obrigatório")
    @Pattern(regexp = "ADMIN|SENIOR|DIRECTOR|DISTRIBUTOR|REPRESENTANT",
             message = "Tipo deve ser ADMIN, SENIOR, DIRECTOR, DISTRIBUTOR ou REPRESENTANT")
    private String type;

    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idRepresentant;
}
