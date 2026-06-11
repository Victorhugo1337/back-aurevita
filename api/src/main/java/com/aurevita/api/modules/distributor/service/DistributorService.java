package com.aurevita.api.modules.distributor.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.admin.support.HierarchyAddressDefaults;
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
        e.setIdDirector(req.getIdDirector());
        e.setIdBranch(req.getIdBranch());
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

    private DistributorResponse toResponse(Distributor e) {
        return DistributorResponse.builder()
                .id(e.getId())
                .idDirector(e.getIdDirector())
                .idBranch(e.getIdBranch())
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

    private Distributor getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Distribuidor", id));
    }
}
