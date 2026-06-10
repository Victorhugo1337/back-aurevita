package com.aurevita.api.modules.seniordirector.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.seniordirector.dto.SeniorDirectorRequest;
import com.aurevita.api.modules.seniordirector.dto.SeniorDirectorResponse;
import com.aurevita.api.modules.seniordirector.service.SeniorDirectorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/senior-directors")
@RequiredArgsConstructor
@Tag(name = "Senior Directors")
@SecurityRequirement(name = "bearerAuth")
public class SeniorDirectorController {

    private final SeniorDirectorService service;

    @GetMapping
    public ApiResponse<PageResponse<SeniorDirectorResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.from(service.findAll(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ApiResponse<SeniorDirectorResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SeniorDirectorResponse> create(@Valid @RequestBody SeniorDirectorRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<SeniorDirectorResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody SeniorDirectorRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
