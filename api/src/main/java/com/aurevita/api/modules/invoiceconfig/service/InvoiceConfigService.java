package com.aurevita.api.modules.invoiceconfig.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigRequest;
import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigResponse;
import com.aurevita.api.modules.invoiceconfig.entity.InvoiceConfig;
import com.aurevita.api.modules.invoiceconfig.mapper.InvoiceConfigMapper;
import com.aurevita.api.modules.invoiceconfig.repository.InvoiceConfigRepository;
import com.aurevita.api.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvoiceConfigService {

    private final InvoiceConfigRepository repository;
    private final InvoiceConfigMapper mapper;

    public InvoiceConfigResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    public InvoiceConfigResponse findByBranch(Long idBranch) {
        return repository.findByIdBranch(idBranch)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Configuração de nota para filial " + idBranch));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceConfigResponse create(InvoiceConfigRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceConfigResponse update(Long id, InvoiceConfigRequest request) {
        InvoiceConfig config = getOrThrow(id);
        mapper.updateEntity(request, config);
        return mapper.toResponse(repository.save(config));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        InvoiceConfig config = getOrThrow(id);
        config.setDeleted(true);
        config.setDeletedAt(LocalDateTime.now());
        config.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(config);
    }

    private InvoiceConfig getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InvoiceConfig", id));
    }
}
