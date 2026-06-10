package com.aurevita.api.modules.distributor.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.distributor.dto.DistributorRequest;
import com.aurevita.api.modules.distributor.dto.DistributorResponse;
import com.aurevita.api.modules.distributor.entity.Distributor;
import com.aurevita.api.modules.distributor.repository.DistributorRepository;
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
public class DistributorService {

    private final DistributorRepository repository;

    public Page<DistributorResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public DistributorResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public DistributorResponse create(DistributorRequest req) {
        Distributor e = new Distributor();
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public DistributorResponse update(Long id, DistributorRequest req) {
        Distributor e = getOrThrow(id);
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        Distributor e = getOrThrow(id);
        e.setDeleted(true);
        e.setDeletedAt(LocalDateTime.now());
        e.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(e);
    }

    private void fromRequest(DistributorRequest req, Distributor e) {
        e.setIdUser(req.getIdUser()); e.setIdDirector(req.getIdDirector());
        e.setIdBranch(req.getIdBranch()); e.setName(req.getName());
        e.setCpf(req.getCpf()); e.setCnpj(req.getCnpj());
        e.setPhone(req.getPhone()); e.setEmail(req.getEmail()); e.setRegion(req.getRegion());
    }

    private DistributorResponse toResponse(Distributor e) {
        return DistributorResponse.builder()
                .id(e.getId()).idUser(e.getIdUser()).idDirector(e.getIdDirector())
                .idBranch(e.getIdBranch()).name(e.getName()).cpf(e.getCpf()).cnpj(e.getCnpj())
                .phone(e.getPhone()).email(e.getEmail()).region(e.getRegion())
                .build();
    }

    private Distributor getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Distribuidor", id));
    }
}
