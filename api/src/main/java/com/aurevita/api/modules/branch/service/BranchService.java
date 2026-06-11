package com.aurevita.api.modules.branch.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.branch.dto.BranchRequest;
import com.aurevita.api.modules.branch.dto.BranchResponse;
import com.aurevita.api.modules.branch.entity.Branch;
import com.aurevita.api.modules.branch.mapper.BranchMapper;
import com.aurevita.api.modules.branch.repository.BranchRepository;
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
public class BranchService {

    private final BranchRepository repository;
    private final BranchMapper mapper;

    public Page<BranchResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    public BranchResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        Branch branch = mapper.toEntity(request);
        if (branch.getActive() == null) {
            branch.setActive(true);
        }
        return mapper.toResponse(repository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request) {
        Branch branch = getOrThrow(id);
        mapper.updateEntity(request, branch);
        return mapper.toResponse(repository.save(branch));
    }

    @Transactional
    public void delete(Long id) {
        Branch branch = getOrThrow(id);
        branch.setDeleted(true);
        branch.setDeletedAt(LocalDateTime.now());
        branch.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(branch);
    }

    private Branch getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filial", id));
    }
}
