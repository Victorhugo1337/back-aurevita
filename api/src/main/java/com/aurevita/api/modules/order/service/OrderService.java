package com.aurevita.api.modules.order.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.common.order.OrderStatusHelper;
import com.aurevita.api.modules.order.dto.*;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.entity.OrderItem;
import com.aurevita.api.modules.order.entity.VwOrderSummary;
import com.aurevita.api.modules.order.mapper.OrderMapper;
import com.aurevita.api.modules.order.projection.OrderLeadTimeProjection;
import com.aurevita.api.modules.order.repository.OrderItemRepository;
import com.aurevita.api.modules.order.repository.OrderRepository;
import com.aurevita.api.modules.order.repository.VwOrderSummaryRepository;
import com.aurevita.api.modules.product.entity.Product;
import com.aurevita.api.modules.product.repository.ProductRepository;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.OrderScopeService;
import com.aurevita.api.security.SecurityUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class OrderService {

    private static final Map<String, String> ROLE_TO_TYPE_APPROVE = Map.of(
            "REPRESENTANT", "REPRESENTANT",
            "DISTRIBUTOR", "DISTRIBUTOR",
            "DIRECTOR", "DIRECTOR",
            "SENIOR", "SENIOR"
    );

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final VwOrderSummaryRepository summaryRepository;
    private final OrderMapper mapper;
    private final OrderScopeService scopeService;
    private final EntityManager entityManager;
    private final JsonMapper jsonMapper;

    public Page<OrderSummaryResponse> findAll(OrderFilterRequest filter) {
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize());
        Specification<VwOrderSummary> spec = buildSpec(filter).and(scopeService.viewScopeSpec());
        return summaryRepository.findAll(spec, pageable).map(mapper::toSummaryResponse);
    }

    public OrderResponse findById(Long id) {
        Order order = getScopedOrThrow(id);
        return toFullResponse(order);
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request, String idempotencyKey) {
        CustomUserDetails user = requireUser();
        resolveCreateContext(request, user);

        String itemsJson = serializeItems(request.getItems());

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("dbo.sp_create_order");
        query.registerStoredProcedureParameter("idempotencyKey", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("typeApprove", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idBranch", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idRepresentant", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idDistributor", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idDirector", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idSeniorDirector", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("userId", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("itemsJson", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("newOrderId", Long.class, ParameterMode.OUT);

        query.setParameter("idempotencyKey", idempotencyKey);
        query.setParameter("typeApprove", request.getTypeApprove());
        query.setParameter("idBranch", request.getIdBranch());
        query.setParameter("idRepresentant", request.getIdRepresentant());
        query.setParameter("idDistributor", request.getIdDistributor());
        query.setParameter("idDirector", request.getIdDirector());
        query.setParameter("idSeniorDirector", request.getIdSeniorDirector());
        query.setParameter("userId", user.getId());
        query.setParameter("itemsJson", itemsJson);

        query.execute();

        Object rawOrderId = query.getOutputParameterValue("newOrderId");
        if (rawOrderId == null) {
            throw new BusinessException("Procedure sp_create_order não retornou newOrderId");
        }
        Long newOrderId = ((Number) rawOrderId).longValue();
        return findById(newOrderId);
    }

    @Transactional
    public OrderResponse approve(Long id) {
        assertWorkflowAllowed("APPROVE");
        return changeStatus(id, OrderStatusHelper.APPROVED);
    }

    @Transactional
    public OrderResponse reject(Long id) {
        assertWorkflowAllowed("REJECT");
        return changeStatus(id, OrderStatusHelper.REJECTED);
    }

    @Transactional
    public OrderResponse send(Long id) {
        assertWorkflowAllowed("SEND");
        Order order = changeStatusEntity(id, OrderStatusHelper.SENT);
        order.setSend(true);
        return toFullResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse deliver(Long id) {
        assertWorkflowAllowed("DELIVER");
        return changeStatus(id, OrderStatusHelper.DELIVERED);
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        assertWorkflowAllowed("CANCEL");
        return changeStatus(id, OrderStatusHelper.CANCELLED);
    }

    public List<OrderLeadTimeProjection> reportByPeriod(LeadTimeReportRequest request) {
        if (!scopeService.isAdmin()) {
            throw new ForbiddenException("Relatório de lead-time disponível apenas para ADMIN");
        }
        return summaryRepository.findOrdersByPeriod(request.getDe(), request.getAte());
    }

    private OrderResponse changeStatus(Long id, int newStatus) {
        return toFullResponse(orderRepository.save(changeStatusEntity(id, newStatus)));
    }

    private Order changeStatusEntity(Long id, int newStatus) {
        Order order = getScopedOrThrow(id);
        int current = order.getStatus() != null ? order.getStatus() : OrderStatusHelper.PENDING;
        try {
            OrderStatusHelper.assertTransition(current, newStatus);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ex.getMessage());
        }
        order.setStatus(newStatus);
        return order;
    }

    private Specification<VwOrderSummary> buildSpec(OrderFilterRequest f) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();

            if (StringUtils.hasText(f.getStatus())) {
                predicates.add(cb.equal(root.get("statusLabel"), f.getStatus()));
            }
            if (f.getIdBranch() != null) {
                predicates.add(cb.equal(root.get("branchId"), f.getIdBranch()));
            }
            if (f.getIdRepresentant() != null || f.getIdDistributor() != null) {
                Subquery<Long> sq = query.subquery(Long.class);
                Root<Order> orderRoot = sq.from(Order.class);
                sq.select(orderRoot.get("id"));
                var orderPredicates = new ArrayList<Predicate>();
                if (f.getIdRepresentant() != null) {
                    orderPredicates.add(cb.equal(orderRoot.get("idRepresentant"), f.getIdRepresentant()));
                }
                if (f.getIdDistributor() != null) {
                    orderPredicates.add(cb.equal(orderRoot.get("idDistributor"), f.getIdDistributor()));
                }
                sq.where(cb.and(orderPredicates.toArray(new Predicate[0])));
                predicates.add(root.get("orderId").in(sq));
            }
            if (f.getCreatedFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), f.getCreatedFrom()));
            }
            if (f.getCreatedTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), f.getCreatedTo()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void resolveCreateContext(CreateOrderRequest request, CustomUserDetails user) {
        if (!StringUtils.hasText(request.getTypeApprove())
                || "AUTO".equalsIgnoreCase(request.getTypeApprove())) {
            request.setTypeApprove(ROLE_TO_TYPE_APPROVE.get(user.getType()));
        }
        if (request.getTypeApprove() == null) {
            throw new BusinessException("typeApprove não pôde ser determinado para o usuário atual");
        }

        if (request.getIdRepresentant() == null) {
            request.setIdRepresentant(user.getIdRepresentant());
        }
        if (request.getIdDistributor() == null) {
            request.setIdDistributor(user.getIdDistributor());
        }
        if (request.getIdDirector() == null) {
            request.setIdDirector(user.getIdDirector());
        }
        if (request.getIdSeniorDirector() == null) {
            request.setIdSeniorDirector(user.getIdSeniorDirector());
        }

        if (!scopeService.isAdmin()) {
            enforcePartnerScope(user, request);
        }
    }

    private void enforcePartnerScope(CustomUserDetails user, CreateOrderRequest request) {
        switch (user.getType()) {
            case "REPRESENTANT" -> {
                if (user.getIdRepresentant() != null
                        && !user.getIdRepresentant().equals(request.getIdRepresentant())) {
                    throw new ForbiddenException("Representante inválido para o seu perfil");
                }
            }
            case "DISTRIBUTOR" -> {
                if (user.getIdDistributor() != null
                        && !user.getIdDistributor().equals(request.getIdDistributor())) {
                    throw new ForbiddenException("Distribuidor inválido para o seu perfil");
                }
            }
            case "DIRECTOR" -> {
                if (user.getIdDirector() != null
                        && !user.getIdDirector().equals(request.getIdDirector())) {
                    throw new ForbiddenException("Diretor inválido para o seu perfil");
                }
            }
            case "SENIOR" -> {
                if (user.getIdSeniorDirector() != null
                        && !user.getIdSeniorDirector().equals(request.getIdSeniorDirector())) {
                    throw new ForbiddenException("Diretor sênior inválido para o seu perfil");
                }
            }
            default -> throw new ForbiddenException("Perfil não autorizado a criar pedidos");
        }
    }

    private void assertWorkflowAllowed(String action) {
        CustomUserDetails user = requireUser();
        if (scopeService.isAdmin()) {
            return;
        }
        if ("REPRESENTANT".equals(user.getType()) && "CANCEL".equals(action)) {
            return;
        }
        if (List.of("SENIOR", "DIRECTOR", "DISTRIBUTOR").contains(user.getType())) {
            return;
        }
        if ("REPRESENTANT".equals(user.getType())) {
            throw new ForbiddenException("Representante pode apenas cancelar pedidos pendentes");
        }
        throw new ForbiddenException("Ação não permitida para o seu perfil");
    }

    private OrderResponse toFullResponse(Order order) {
        List<OrderItemResponse> items = orderItemRepository.findByIdOrder(order.getId()).stream()
                .map(this::toItemResponse)
                .toList();
        OrderResponse base = mapper.toResponse(order);
        return OrderResponse.builder()
                .id(base.getId())
                .idBranch(base.getIdBranch())
                .idRepresentant(base.getIdRepresentant())
                .idDistributor(base.getIdDistributor())
                .idDirector(base.getIdDirector())
                .idSeniorDirector(base.getIdSeniorDirector())
                .status(base.getStatus())
                .statusLabel(base.getStatusLabel())
                .typeApprove(base.getTypeApprove())
                .typeRequired(base.getTypeRequired())
                .send(base.getSend())
                .paid(base.getPaid())
                .total(base.getTotal())
                .createdAt(base.getCreatedAt())
                .items(items)
                .build();
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        String productName = null;
        String productCode = null;
        if (item.getIdProduct() != null) {
            Product product = productRepository.findById(item.getIdProduct()).orElse(null);
            if (product != null) {
                productName = product.getTitle();
                productCode = product.getCode();
            }
        }
        return OrderItemResponse.builder()
                .id(item.getId())
                .idProduct(item.getIdProduct())
                .idProductPrice(item.getIdProductPrice())
                .productName(productName)
                .productCode(productCode)
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getTotal())
                .build();
    }

    private String serializeItems(List<OrderItemRequest> items) {
        try {
            return jsonMapper.writeValueAsString(items);
        } catch (JacksonException e) {
            throw new BusinessException("Erro ao serializar itens do pedido");
        }
    }

    private Order getScopedOrThrow(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
        scopeService.assertCanAccess(order);
        return order;
    }

    private CustomUserDetails requireUser() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new ForbiddenException("Usuário não autenticado");
        }
        return user;
    }
}
