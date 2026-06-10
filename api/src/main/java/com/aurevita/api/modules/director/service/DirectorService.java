package com.aurevita.api.modules.director.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.director.dto.DirectorRequest;
import com.aurevita.api.modules.director.dto.DirectorResponse;
import com.aurevita.api.modules.director.entity.Director;
import com.aurevita.api.modules.director.repository.DirectorRepository;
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
public class DirectorService {

    private final DirectorRepository repository;

    public Page<DirectorResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public DirectorResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public DirectorResponse create(DirectorRequest req) {
        Director e = new Director();
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public DirectorResponse update(Long id, DirectorRequest req) {
        Director e = getOrThrow(id);
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        Director e = getOrThrow(id);
        e.setDeleted(true);
        e.setDeletedAt(LocalDateTime.now());
        e.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(e);
    }

    private void fromRequest(DirectorRequest req, Director e) {
        e.setIdUser(req.getIdUser()); e.setIdSeniorDirector(req.getIdSeniorDirector());
        e.setName(req.getName()); e.setCpf(req.getCpf());
        e.setPhone(req.getPhone()); e.setEmail(req.getEmail());
    }

    private DirectorResponse toResponse(Director e) {
        return DirectorResponse.builder()
                .id(e.getId()).idUser(e.getIdUser()).idSeniorDirector(e.getIdSeniorDirector())
                .name(e.getName()).cpf(e.getCpf()).phone(e.getPhone()).email(e.getEmail())
                .build();
    }

    private Director getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diretor", id));
    }
}
