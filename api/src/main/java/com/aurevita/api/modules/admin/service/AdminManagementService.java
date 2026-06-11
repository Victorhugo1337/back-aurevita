package com.aurevita.api.modules.admin.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.admin.dto.AdminClientResponse;
import com.aurevita.api.modules.admin.dto.AdminCreateAdminRequest;
import com.aurevita.api.modules.admin.dto.AdminCreateClientRequest;
import com.aurevita.api.modules.admin.support.HierarchyAddressDefaults;
import com.aurevita.api.modules.director.entity.Director;
import com.aurevita.api.modules.director.repository.DirectorRepository;
import com.aurevita.api.modules.distributor.entity.Distributor;
import com.aurevita.api.modules.distributor.repository.DistributorRepository;
import com.aurevita.api.modules.representant.entity.Representant;
import com.aurevita.api.modules.representant.repository.RepresentantRepository;
import com.aurevita.api.modules.seniordirector.entity.SeniorDirector;
import com.aurevita.api.modules.seniordirector.repository.SeniorDirectorRepository;
import com.aurevita.api.modules.user.dto.UserResponse;
import com.aurevita.api.modules.user.entity.User;
import com.aurevita.api.modules.user.mapper.UserMapper;
import com.aurevita.api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminManagementService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final SeniorDirectorRepository seniorDirectorRepository;
    private final DirectorRepository directorRepository;
    private final DistributorRepository distributorRepository;
    private final RepresentantRepository representantRepository;

    public Page<AdminClientResponse> listClients(Pageable pageable) {
        return userRepository.findByTypeInAndDeletedFalse(
                        java.util.List.of("SENIOR", "DIRECTOR", "DISTRIBUTOR", "REPRESENTANT"), pageable)
                .map(this::toClientResponse);
    }

    @Transactional
    public UserResponse createAdmin(AdminCreateAdminRequest request) {
        assertEmailAvailable(request.getEmail());
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .type("ADMIN")
                .build();
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public AdminClientResponse createClient(AdminCreateClientRequest request) {
        assertEmailAvailable(request.getEmail());
        return switch (request.getType()) {
            case "SENIOR" -> createSeniorClient(request);
            case "DIRECTOR" -> createDirectorClient(request);
            case "DISTRIBUTOR" -> createDistributorClient(request);
            case "REPRESENTANT" -> createRepresentantClient(request);
            default -> throw new BusinessException("Tipo de cliente inválido: " + request.getType());
        };
    }

    private AdminClientResponse createSeniorClient(AdminCreateClientRequest request) {
        SeniorDirector senior = seniorDirectorRepository.save(buildSenior(request));
        User user = saveNetworkUser(request, senior.getId(), null, null, null);
        return toClientResponse(user, senior.getId(), request.getDocument());
    }

    private AdminClientResponse createDirectorClient(AdminCreateClientRequest request) {
        if (request.getIdSeniorDirector() == null) {
            throw new BusinessException("idSeniorDirector é obrigatório para diretor");
        }
        if (!seniorDirectorRepository.existsById(request.getIdSeniorDirector())) {
            throw new ResourceNotFoundException("Diretor sênior", request.getIdSeniorDirector());
        }
        Director director = directorRepository.save(buildDirector(request));
        User user = saveNetworkUser(request, request.getIdSeniorDirector(), director.getId(), null, null);
        return toClientResponse(user, director.getId(), request.getDocument());
    }

    private AdminClientResponse createDistributorClient(AdminCreateClientRequest request) {
        if (request.getIdDirector() == null) {
            throw new BusinessException("idDirector é obrigatório para distribuidor");
        }
        if (!directorRepository.existsById(request.getIdDirector())) {
            throw new ResourceNotFoundException("Diretor", request.getIdDirector());
        }
        Distributor distributor = distributorRepository.save(buildDistributor(request));
        User user = saveNetworkUser(request, null, request.getIdDirector(), distributor.getId(), null);
        return toClientResponse(user, distributor.getId(), request.getDocument());
    }

    private AdminClientResponse createRepresentantClient(AdminCreateClientRequest request) {
        if (request.getIdDistributor() == null) {
            throw new BusinessException("idDistributor é obrigatório para representante");
        }
        Distributor distributor = distributorRepository.findById(request.getIdDistributor())
                .orElseThrow(() -> new ResourceNotFoundException("Distribuidor", request.getIdDistributor()));
        Representant representant = representantRepository.save(buildRepresentant(request));
        User user = saveNetworkUser(request, null, distributor.getIdDirector(), request.getIdDistributor(),
                representant.getId());
        return toClientResponse(user, representant.getId(), request.getDocument());
    }

    private User saveNetworkUser(AdminCreateClientRequest request, Long idSeniorDirector, Long idDirector,
                                 Long idDistributor, Long idRepresentant) {
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .type(request.getType())
                .idSeniorDirector(idSeniorDirector)
                .idDirector(idDirector)
                .idDistributor(idDistributor)
                .idRepresentant(idRepresentant)
                .build();
        return userRepository.save(user);
    }

    private SeniorDirector buildSenior(AdminCreateClientRequest req) {
        return SeniorDirector.builder()
                .name(req.getName())
                .document(req.getDocument())
                .phone(req.getPhone())
                .address(HierarchyAddressDefaults.address(req.getAddress()))
                .number(HierarchyAddressDefaults.number(req.getNumber()))
                .district(HierarchyAddressDefaults.district(req.getDistrict()))
                .zipCode(HierarchyAddressDefaults.zipCode(req.getZipCode()))
                .city(HierarchyAddressDefaults.city(req.getCity()))
                .state(HierarchyAddressDefaults.state(req.getState()))
                .complement(req.getComplement())
                .ie(req.getIe())
                .build();
    }

    private Director buildDirector(AdminCreateClientRequest req) {
        return Director.builder()
                .name(req.getName())
                .document(req.getDocument())
                .phone(req.getPhone())
                .address(HierarchyAddressDefaults.address(req.getAddress()))
                .number(HierarchyAddressDefaults.number(req.getNumber()))
                .district(HierarchyAddressDefaults.district(req.getDistrict()))
                .zipCode(HierarchyAddressDefaults.zipCode(req.getZipCode()))
                .city(HierarchyAddressDefaults.city(req.getCity()))
                .state(HierarchyAddressDefaults.state(req.getState()))
                .complement(req.getComplement())
                .ie(req.getIe())
                .idSeniorDirector(req.getIdSeniorDirector())
                .build();
    }

    private Distributor buildDistributor(AdminCreateClientRequest req) {
        return Distributor.builder()
                .name(req.getName())
                .document(req.getDocument())
                .phone(req.getPhone())
                .address(HierarchyAddressDefaults.address(req.getAddress()))
                .number(HierarchyAddressDefaults.number(req.getNumber()))
                .district(HierarchyAddressDefaults.district(req.getDistrict()))
                .zipCode(HierarchyAddressDefaults.zipCode(req.getZipCode()))
                .city(HierarchyAddressDefaults.city(req.getCity()))
                .state(HierarchyAddressDefaults.state(req.getState()))
                .complement(req.getComplement())
                .ie(req.getIe())
                .idDirector(req.getIdDirector())
                .idBranch(req.getIdBranch())
                .build();
    }

    private Representant buildRepresentant(AdminCreateClientRequest req) {
        return Representant.builder()
                .name(req.getName())
                .document(req.getDocument())
                .phone(req.getPhone())
                .address(HierarchyAddressDefaults.address(req.getAddress()))
                .number(HierarchyAddressDefaults.number(req.getNumber()))
                .district(HierarchyAddressDefaults.district(req.getDistrict()))
                .zipCode(HierarchyAddressDefaults.zipCode(req.getZipCode()))
                .city(HierarchyAddressDefaults.city(req.getCity()))
                .state(HierarchyAddressDefaults.state(req.getState()))
                .complement(req.getComplement())
                .ie(req.getIe())
                .idDistributor(req.getIdDistributor())
                .build();
    }

    private void assertEmailAvailable(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("E-mail já cadastrado: " + email);
        }
    }

    private AdminClientResponse toClientResponse(User user) {
        return toClientResponse(user, resolveHierarchyId(user), null);
    }

    private AdminClientResponse toClientResponse(User user, Long hierarchyId, String document) {
        return AdminClientResponse.builder()
                .userId(user.getId())
                .hierarchyId(hierarchyId)
                .type(user.getType())
                .name(user.getName())
                .document(document)
                .email(user.getEmail())
                .phone(null)
                .idSeniorDirector(user.getIdSeniorDirector())
                .idDirector(user.getIdDirector())
                .idDistributor(user.getIdDistributor())
                .idBranch(null)
                .createdAt(user.getCreatedAt())
                .build();
    }

    private Long resolveHierarchyId(User user) {
        return switch (user.getType()) {
            case "SENIOR" -> user.getIdSeniorDirector();
            case "DIRECTOR" -> user.getIdDirector();
            case "DISTRIBUTOR" -> user.getIdDistributor();
            case "REPRESENTANT" -> user.getIdRepresentant();
            default -> null;
        };
    }
}
