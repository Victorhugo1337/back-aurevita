package com.aurevita.api.modules.branch.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BranchResponse {

    private Long id;
    private String name;
    private String code;
    private String state;
    private String city;
    private String region;
    private Boolean active;
}
