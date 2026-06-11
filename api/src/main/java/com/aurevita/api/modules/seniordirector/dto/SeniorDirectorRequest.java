package com.aurevita.api.modules.seniordirector.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeniorDirectorRequest {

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
}
