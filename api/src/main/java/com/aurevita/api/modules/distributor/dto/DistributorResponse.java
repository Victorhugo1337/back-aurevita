package com.aurevita.api.modules.distributor.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DistributorResponse {

    private Long id;
    private Long idDirector;
    private Long idBranch;
    private String name;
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
    private Boolean automaticRepass;
}
