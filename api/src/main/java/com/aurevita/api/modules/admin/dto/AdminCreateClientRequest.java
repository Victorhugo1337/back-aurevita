package com.aurevita.api.modules.admin.dto;

import com.aurevita.api.common.validation.PasswordPolicy;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminCreateClientRequest {

    @NotBlank(message = "Tipo é obrigatório")
    @Pattern(regexp = "SENIOR|DIRECTOR|DISTRIBUTOR|REPRESENTANT",
            message = "Tipo deve ser SENIOR, DIRECTOR, DISTRIBUTOR ou REPRESENTANT")
    private String type;

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @NotBlank(message = "Documento é obrigatório")
    private String document;

    private String phone;
    private String address;
    private String number;
    private String district;
    private String zipCode;
    private String city;
    private String state;
    private String complement;
    private String ie;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
    private String password;

    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idBranch;
}
