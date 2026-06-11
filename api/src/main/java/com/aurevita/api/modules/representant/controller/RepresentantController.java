package com.aurevita.api.modules.representant.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.representant.dto.RepresentantRequest;
import com.aurevita.api.modules.representant.dto.RepresentantResponse;
import com.aurevita.api.modules.representant.service.RepresentantService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/representants")
@RequiredArgsConstructor
@Tag(name = "Representantes")
@SecurityRequirement(name = "bearerAuth")
public class RepresentantController {

    private final RepresentantService service;

    @GetMapping
    public ApiResponse<PageResponse<RepresentantResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.from(service.findAll(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ApiResponse<RepresentantResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SENIOR')")
    public ApiResponse<RepresentantResponse> create(@Valid @RequestBody RepresentantRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RepresentantResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody RepresentantRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
