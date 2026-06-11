package com.aurevita.api.modules.director.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.admin.support.HierarchyAddressDefaults;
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
        e.setIdSeniorDirector(req.getIdSeniorDirector());
        e.setName(req.getName());
        e.setDocument(req.getDocument());
        e.setPhone(req.getPhone());
        e.setAddress(HierarchyAddressDefaults.address(req.getAddress()));
        e.setNumber(HierarchyAddressDefaults.number(req.getNumber()));
        e.setDistrict(HierarchyAddressDefaults.district(req.getDistrict()));
        e.setZipCode(HierarchyAddressDefaults.zipCode(req.getZipCode()));
        e.setCity(HierarchyAddressDefaults.city(req.getCity()));
        e.setState(HierarchyAddressDefaults.state(req.getState()));
        e.setComplement(req.getComplement());
        e.setIe(req.getIe());
        if (req.getAutomaticRepass() != null) {
            e.setAutomaticRepass(req.getAutomaticRepass());
        }
    }

    private DirectorResponse toResponse(Director e) {
        return DirectorResponse.builder()
                .id(e.getId())
                .idSeniorDirector(e.getIdSeniorDirector())
                .name(e.getName())
                .document(e.getDocument())
                .phone(e.getPhone())
                .address(e.getAddress())
                .number(e.getNumber())
                .district(e.getDistrict())
                .zipCode(e.getZipCode())
                .city(e.getCity())
                .state(e.getState())
                .complement(e.getComplement())
                .ie(e.getIe())
                .automaticRepass(e.getAutomaticRepass())
                .build();
    }

    private Director getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diretor", id));
    }
}
