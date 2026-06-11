package com.aurevita.api.modules.invoiceconfig.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigRequest;
import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigResponse;
import com.aurevita.api.modules.invoiceconfig.service.InvoiceConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invoice-config")
@RequiredArgsConstructor
@Tag(name = "Configuração de Nota Fiscal")
@SecurityRequirement(name = "bearerAuth")
public class InvoiceConfigController {

    private final InvoiceConfigService service;

    @GetMapping("/{id}")
    @Operation(summary = "Buscar configuração por ID")
    public ApiResponse<InvoiceConfigResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @GetMapping("/current")
    @Operation(summary = "Buscar configuração ativa de nota fiscal")
    public ApiResponse<InvoiceConfigResponse> findCurrent() {
        return ApiResponse.ok(service.findFirst());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar configuração")
    public ApiResponse<InvoiceConfigResponse> create(@Valid @RequestBody InvoiceConfigRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar configuração")
    public ApiResponse<InvoiceConfigResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody InvoiceConfigRequest request) {
        return ApiResponse.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover configuração")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
