package com.aurevita.api.modules.movement.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.movement.dto.MovementRequest;
import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.movement.entity.Movement;
import com.aurevita.api.modules.movement.mapper.MovementMapper;
import com.aurevita.api.modules.movement.repository.MovementRepository;
import com.aurevita.api.modules.product.repository.ProductRepository;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.MovementScopeService;
import com.aurevita.api.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovementService {

    private final MovementRepository repository;
    private final MovementMapper mapper;
    private final MovementScopeService scopeService;
    private final ProductRepository productRepository;

    public Page<MovementResponse> findAll(Pageable pageable) {
        return repository.findAll(scopeService.scopeSpec(), pageable)
                .map(this::toEnrichedResponse);
    }

    public MovementResponse findById(Long id) {
        Movement movement = getOrThrow(id);
        scopeService.assertCanAccess(movement);
        return toEnrichedResponse(movement);
    }

    @Transactional
    public MovementResponse create(MovementRequest request) {
        applyScopeOnCreate(request);
        Movement movement = mapper.toEntity(request);
        if (!StringUtils.hasText(movement.getDescription())) {
            movement.setDescription("Movimentação manual");
        }
        return toEnrichedResponse(repository.save(movement));
    }

    @Transactional
    public void delete(Long id) {
        Movement movement = getOrThrow(id);
        scopeService.assertCanAccess(movement);
        movement.setDeleted(true);
        movement.setDeletedAt(LocalDateTime.now());
        movement.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(movement);
    }

    private void applyScopeOnCreate(MovementRequest request) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || "ADMIN".equals(user.getType())) {
            return;
        }
        switch (user.getType()) {
            case "REPRESENTANT" -> {
                request.setIdRepresentant(user.getIdRepresentant());
                if (user.getIdDistributor() != null) {
                    request.setIdDistributor(user.getIdDistributor());
                }
            }
            case "DISTRIBUTOR" -> request.setIdDistributor(user.getIdDistributor());
            default -> { /* DIRECTOR/SENIOR informam idDistributor no body */ }
        }
    }

    private MovementResponse toEnrichedResponse(Movement movement) {
        MovementResponse base = mapper.toResponse(movement);
        String productName = productRepository.findById(movement.getIdProduct())
                .map(p -> p.getTitle())
                .orElse(null);
        return MovementResponse.builder()
                .id(base.getId())
                .idProduct(base.getIdProduct())
                .productName(productName)
                .idRepresentant(base.getIdRepresentant())
                .idDistributor(base.getIdDistributor())
                .type(base.getType())
                .quantity(base.getQuantity())
                .price(base.getPrice())
                .group(base.getGroup())
                .description(base.getDescription())
                .manual(base.getManual())
                .createdAt(base.getCreatedAt())
                .build();
    }

    private Movement getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimentação", id));
    }
}
