package com.aurevita.api.modules.branch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BranchRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String phone;
    private String cnpj;
}
