package com.aurevita.api.modules.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LeadTimeReportRequest {

    @NotNull(message = "Data inicial é obrigatória")
    private LocalDateTime de;

    @NotNull(message = "Data final é obrigatória")
    private LocalDateTime ate;
}
