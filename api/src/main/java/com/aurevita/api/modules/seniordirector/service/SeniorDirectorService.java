package com.aurevita.api.modules.seniordirector.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.admin.support.HierarchyAddressDefaults;
import com.aurevita.api.modules.seniordirector.dto.SeniorDirectorRequest;
import com.aurevita.api.modules.seniordirector.dto.SeniorDirectorResponse;
import com.aurevita.api.modules.seniordirector.entity.SeniorDirector;
import com.aurevita.api.modules.seniordirector.repository.SeniorDirectorRepository;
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
public class SeniorDirectorService {

    private final SeniorDirectorRepository repository;

    public Page<SeniorDirectorResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public SeniorDirectorResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public SeniorDirectorResponse create(SeniorDirectorRequest req) {
        SeniorDirector entity = new SeniorDirector();
        fromRequest(req, entity);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public SeniorDirectorResponse update(Long id, SeniorDirectorRequest req) {
        SeniorDirector entity = getOrThrow(id);
        fromRequest(req, entity);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        SeniorDirector entity = getOrThrow(id);
        entity.setDeleted(true);
        entity.setDeletedAt(LocalDateTime.now());
        entity.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(entity);
    }

    private void fromRequest(SeniorDirectorRequest req, SeniorDirector e) {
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
    }

    private SeniorDirectorResponse toResponse(SeniorDirector e) {
        return SeniorDirectorResponse.builder()
                .id(e.getId())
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
                .build();
    }

    private SeniorDirector getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SeniorDirector", id));
    }
}
