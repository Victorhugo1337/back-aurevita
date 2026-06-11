package com.aurevita.api.modules.distributor.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.distributor.dto.DistributorRequest;
import com.aurevita.api.modules.distributor.dto.DistributorResponse;
import com.aurevita.api.modules.distributor.service.DistributorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/distributors")
@RequiredArgsConstructor
@Tag(name = "Distribuidores")
@SecurityRequirement(name = "bearerAuth")
public class DistributorController {

    private final DistributorService service;

    @GetMapping
    public ApiResponse<PageResponse<DistributorResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.from(service.findAll(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ApiResponse<DistributorResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SENIOR')")
    public ApiResponse<DistributorResponse> create(@Valid @RequestBody DistributorRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DistributorResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody DistributorRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
