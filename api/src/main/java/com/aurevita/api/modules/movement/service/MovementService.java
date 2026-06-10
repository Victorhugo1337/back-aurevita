package com.aurevita.api.modules.movement.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.movement.dto.MovementRequest;
import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.movement.entity.Movement;
import com.aurevita.api.modules.movement.mapper.MovementMapper;
import com.aurevita.api.modules.movement.repository.MovementRepository;
import com.aurevita.api.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovementService {

    private final MovementRepository repository;
    private final MovementMapper mapper;

    public Page<MovementResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    public MovementResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public MovementResponse create(MovementRequest request) {
        // Ao salvar o INSERT, o trigger tr_movements_stock atualiza stock_balances
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public void delete(Long id) {
        Movement movement = getOrThrow(id);
        movement.setDeleted(true);
        movement.setDeletedAt(LocalDateTime.now());
        movement.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(movement);
    }

    private Movement getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimentação", id));
    }
}
