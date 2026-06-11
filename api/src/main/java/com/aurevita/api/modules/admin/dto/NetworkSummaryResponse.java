package com.aurevita.api.modules.admin.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NetworkSummaryResponse {

    private long seniorDirectors;
    private long directors;
    private long distributors;
    private long representants;
    private long users;
}
