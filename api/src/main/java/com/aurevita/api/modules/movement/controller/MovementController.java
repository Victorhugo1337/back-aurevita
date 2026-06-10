package com.aurevita.api.modules.movement.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.movement.dto.MovementRequest;
import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.movement.service.MovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movements")
@RequiredArgsConstructor
@Tag(name = "Movimentações de Estoque")
@SecurityRequirement(name = "bearerAuth")
public class MovementController {

    private final MovementService service;

    @GetMapping
    @Operation(summary = "Listar movimentações")
    public ApiResponse<PageResponse<MovementResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.from(service.findAll(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar movimentação por ID")
    public ApiResponse<MovementResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar movimentação (trigger atualiza stock_balances)")
    public ApiResponse<MovementResponse> create(@Valid @RequestBody MovementRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover movimentação (soft delete)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
