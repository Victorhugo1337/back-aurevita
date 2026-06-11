package com.aurevita.api.modules.representant.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.admin.support.HierarchyAddressDefaults;
import com.aurevita.api.modules.representant.dto.RepresentantRequest;
import com.aurevita.api.modules.representant.dto.RepresentantResponse;
import com.aurevita.api.modules.representant.entity.Representant;
import com.aurevita.api.modules.representant.repository.RepresentantRepository;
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
public class RepresentantService {

    private final RepresentantRepository repository;

    public Page<RepresentantResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public RepresentantResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public RepresentantResponse create(RepresentantRequest req) {
        Representant e = new Representant();
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public RepresentantResponse update(Long id, RepresentantRequest req) {
        Representant e = getOrThrow(id);
        fromRequest(req, e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        Representant e = getOrThrow(id);
        e.setDeleted(true);
        e.setDeletedAt(LocalDateTime.now());
        e.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(e);
    }

    private void fromRequest(RepresentantRequest req, Representant e) {
        e.setIdDistributor(req.getIdDistributor());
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

    private RepresentantResponse toResponse(Representant e) {
        return RepresentantResponse.builder()
                .id(e.getId())
                .idDistributor(e.getIdDistributor())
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

    private Representant getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Representante", id));
    }
}
