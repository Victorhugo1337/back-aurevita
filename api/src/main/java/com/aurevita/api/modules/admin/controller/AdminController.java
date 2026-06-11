package com.aurevita.api.modules.admin.controller;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.common.dto.PageResponse;
import com.aurevita.api.modules.admin.dto.AdminClientResponse;
import com.aurevita.api.modules.admin.dto.AdminCreateAdminRequest;
import com.aurevita.api.modules.admin.dto.AdminCreateClientRequest;
import com.aurevita.api.modules.admin.dto.NetworkSummaryResponse;
import com.aurevita.api.modules.admin.service.AdminManagementService;
import com.aurevita.api.modules.director.repository.DirectorRepository;
import com.aurevita.api.modules.distributor.repository.DistributorRepository;
import com.aurevita.api.modules.representant.repository.RepresentantRepository;
import com.aurevita.api.modules.seniordirector.repository.SeniorDirectorRepository;
import com.aurevita.api.modules.user.dto.UserResponse;
import com.aurevita.api.modules.user.repository.UserRepository;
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
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminManagementService adminManagementService;
    private final SeniorDirectorRepository seniorDirectorRepository;
    private final DirectorRepository directorRepository;
    private final DistributorRepository distributorRepository;
    private final RepresentantRepository representantRepository;
    private final UserRepository userRepository;

    @GetMapping("/network-summary")
    @Operation(summary = "Contagem da rede B2B (tela Clientes)")
    public ApiResponse<NetworkSummaryResponse> networkSummary() {
        return ApiResponse.ok(NetworkSummaryResponse.builder()
                .seniorDirectors(seniorDirectorRepository.count())
                .directors(directorRepository.count())
                .distributors(distributorRepository.count())
                .representants(representantRepository.count())
                .users(userRepository.count())
                .build());
    }

    @GetMapping("/clients")
    @Operation(summary = "Listar clientes da rede (usuários parceiros)")
    public ApiResponse<PageResponse<AdminClientResponse>> listClients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.from(
                adminManagementService.listClients(PageRequest.of(page, size))));
    }

    @PostMapping("/clients")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar cliente B2B (sênior, diretor, distribuidor ou representante)")
    public ApiResponse<AdminClientResponse> createClient(@Valid @RequestBody AdminCreateClientRequest request) {
        return ApiResponse.ok(adminManagementService.createClient(request), "Cliente cadastrado com sucesso");
    }

    @PostMapping("/admins")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adicionar administrador à plataforma")
    public ApiResponse<UserResponse> createAdmin(@Valid @RequestBody AdminCreateAdminRequest request) {
        return ApiResponse.ok(adminManagementService.createAdmin(request), "Administrador cadastrado com sucesso");
    }
}
