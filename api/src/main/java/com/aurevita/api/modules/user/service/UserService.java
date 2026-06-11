package com.aurevita.api.modules.user.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.user.dto.UserRequest;
import com.aurevita.api.modules.user.dto.UserResponse;
import com.aurevita.api.modules.user.entity.User;
import com.aurevita.api.modules.user.mapper.UserMapper;
import com.aurevita.api.modules.user.repository.UserRepository;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> SENIOR_MANAGED_TYPES = Set.of("DIRECTOR", "DISTRIBUTOR", "REPRESENTANT");

    public Page<UserResponse> findAll(Pageable pageable) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current != null && "SENIOR".equals(current.getType())) {
            if (current.getIdSeniorDirector() == null) {
                return Page.empty(pageable);
            }
            return repository.findByIdSeniorDirector(current.getIdSeniorDirector(), pageable)
                    .map(mapper::toResponse);
        }
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    public UserResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        applySeniorRules(request, null);
        if (repository.existsByEmail(request.getEmail())) {
            throw new BusinessException("E-mail já cadastrado: " + request.getEmail());
        }
        User user = mapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return mapper.toResponse(repository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = getOrThrow(id);
        assertSeniorCanAccess(user);
        applySeniorRules(request, user);
        mapper.updateEntity(request, user);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return mapper.toResponse(repository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User user = getOrThrow(id);
        assertSeniorCanAccess(user);
        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setDeletedUser(SecurityUtils.getCurrentUsername());
        repository.save(user);
    }

    private User getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }

    private void applySeniorRules(UserRequest request, User existing) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current == null || "ADMIN".equals(current.getType())) {
            return;
        }
        if (!"SENIOR".equals(current.getType())) {
            throw new ForbiddenException("Sem permissão para gerenciar usuários");
        }
        if (!SENIOR_MANAGED_TYPES.contains(request.getType())) {
            throw new ForbiddenException("Diretor sênior só pode cadastrar diretores, distribuidores ou representantes");
        }
        if (current.getIdSeniorDirector() == null) {
            throw new ForbiddenException("Usuário sênior sem vínculo hierárquico");
        }
        request.setIdSeniorDirector(current.getIdSeniorDirector());
    }

    private void assertSeniorCanAccess(User user) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current == null || "ADMIN".equals(current.getType())) {
            return;
        }
        if (!"SENIOR".equals(current.getType())) {
            throw new ForbiddenException("Sem permissão para gerenciar usuários");
        }
        if (user.getIdSeniorDirector() == null
                || !user.getIdSeniorDirector().equals(current.getIdSeniorDirector())) {
            throw new ForbiddenException("Usuário fora do escopo da sua rede");
        }
        if (!SENIOR_MANAGED_TYPES.contains(user.getType())) {
            throw new ForbiddenException("Sem permissão para alterar este perfil");
        }
    }
}
