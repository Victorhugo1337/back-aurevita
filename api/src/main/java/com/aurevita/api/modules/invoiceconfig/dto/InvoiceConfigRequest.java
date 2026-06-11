package com.aurevita.api.modules.invoiceconfig.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceConfigRequest {

    @NotNull(message = "Volume é obrigatório")
    @Positive(message = "Volume deve ser positivo")
    private Integer volume;

    @NotNull(message = "Peso líquido é obrigatório")
    @Positive(message = "Peso líquido deve ser positivo")
    private Integer netWeight;

    @NotNull(message = "Peso bruto é obrigatório")
    @Positive(message = "Peso bruto deve ser positivo")
    private Integer grossWeight;

    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private Integer quantity;
}
