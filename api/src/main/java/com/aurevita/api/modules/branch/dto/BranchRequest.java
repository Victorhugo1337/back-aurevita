package com.aurevita.api.modules.branch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BranchRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @NotBlank(message = "Código é obrigatório")
    private String code;

    @NotBlank(message = "Estado é obrigatório")
    private String state;

    @NotBlank(message = "Cidade é obrigatória")
    private String city;

    private String region;
    private Boolean active;
}
