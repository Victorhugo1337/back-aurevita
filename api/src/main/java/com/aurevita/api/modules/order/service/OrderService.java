package com.aurevita.api.modules.order.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.order.dto.*;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.entity.VwOrderSummary;
import com.aurevita.api.modules.order.mapper.OrderMapper;
import com.aurevita.api.modules.order.projection.OrderLeadTimeProjection;
import com.aurevita.api.modules.order.repository.OrderRepository;
import com.aurevita.api.modules.order.repository.VwOrderSummaryRepository;
import com.aurevita.api.security.SecurityUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class OrderService {

    private static final Set<String> VALID_TRANSITIONS = Set.of(
            "PENDING->APPROVED", "PENDING->REJECTED", "PENDING->CANCELLED",
            "APPROVED->SENT", "APPROVED->CANCELLED",
            "SENT->DELIVERED", "SENT->CANCELLED"
    );

    private final OrderRepository orderRepository;
    private final VwOrderSummaryRepository summaryRepository;
    private final OrderMapper mapper;
    private final EntityManager entityManager;
    private final JsonMapper jsonMapper;

    /** Lista resumida usando a view vw_order_summary */
    public Page<OrderSummaryResponse> findAll(OrderFilterRequest filter) {
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize());
        Specification<VwOrderSummary> spec = buildSpec(filter);
        return summaryRepository.findAll(spec, pageable).map(mapper::toSummaryResponse);
    }

    public OrderResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    /** Cria pedido via stored procedure sp_create_order (idempotente via chave) */
    @Transactional
    public OrderResponse create(CreateOrderRequest request, String idempotencyKey) {
        String itemsJson = serializeItems(request.getItems());

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("dbo.sp_create_order");
        query.registerStoredProcedureParameter("idempotencyKey", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("typeApprove",    String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("idBranch",       Long.class,   ParameterMode.IN);
        query.registerStoredProcedureParameter("idRepresentant", Long.class,   ParameterMode.IN);
        query.registerStoredProcedureParameter("idDistributor",  Long.class,   ParameterMode.IN);
        query.registerStoredProcedureParameter("idDirector",     Long.class,   ParameterMode.IN);
        query.registerStoredProcedureParameter("idSeniorDirector", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("userId",         Long.class,   ParameterMode.IN);
        query.registerStoredProcedureParameter("itemsJson",      String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("newOrderId",     Long.class,   ParameterMode.OUT);

        query.setParameter("idempotencyKey",   idempotencyKey);
        query.setParameter("typeApprove",      request.getTypeApprove());
        query.setParameter("idBranch",         request.getIdBranch());
        query.setParameter("idRepresentant",   request.getIdRepresentant());
        query.setParameter("idDistributor",    request.getIdDistributor());
        query.setParameter("idDirector",       request.getIdDirector());
        query.setParameter("idSeniorDirector", request.getIdSeniorDirector());
        query.setParameter("userId",           SecurityUtils.getCurrentUserId());
        query.setParameter("itemsJson",        itemsJson);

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
        return changeStatus(id, "APPROVED");
    }

    @Transactional
    public OrderResponse reject(Long id) {
        return changeStatus(id, "REJECTED");
    }

    @Transactional
    public OrderResponse send(Long id) {
        Order order = changeStatusEntity(id, "SENT");
        order.setSend(true);
        order.setSentAt(LocalDateTime.now());
        return mapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse deliver(Long id) {
        Order order = changeStatusEntity(id, "DELIVERED");
        order.setDeliveredAt(LocalDateTime.now());
        return mapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        return changeStatus(id, "CANCELLED");
    }

    /** Relatório via fn_orders_by_period */
    public List<OrderLeadTimeProjection> reportByPeriod(LeadTimeReportRequest request) {
        return summaryRepository.findOrdersByPeriod(request.getDe(), request.getAte());
    }

    // ---------- helpers ----------

    private OrderResponse changeStatus(Long id, String newStatus) {
        return mapper.toResponse(orderRepository.save(changeStatusEntity(id, newStatus)));
    }

    private Order changeStatusEntity(Long id, String newStatus) {
        Order order = getOrThrow(id);
        String transition = order.getStatus() + "->" + newStatus;
        if (!VALID_TRANSITIONS.contains(transition)) {
            throw new BusinessException(
                    "Transição inválida: " + order.getStatus() + " → " + newStatus);
        }
        order.setStatus(newStatus);
        setStatusTimestamp(order, newStatus);
        // O UPDATE aciona tr_orders_status_history automaticamente
        return order;
    }

    private void setStatusTimestamp(Order order, String status) {
        LocalDateTime now = LocalDateTime.now();
        switch (status) {
            case "APPROVED"  -> order.setApprovedAt(now);
            case "REJECTED"  -> order.setRejectedAt(now);
            case "CANCELLED" -> order.setCancelledAt(now);
            default -> { /* SENT/DELIVERED setados pelos métodos específicos */ }
        }
    }

    private Specification<VwOrderSummary> buildSpec(OrderFilterRequest f) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (StringUtils.hasText(f.getStatus())) {
                predicates.add(cb.equal(root.get("statusLabel"), f.getStatus()));
            }
            if (f.getIdBranch() != null) {
                predicates.add(cb.equal(root.get("branchId"), f.getIdBranch()));
            }
            if (f.getIdRepresentant() != null) {
                // TODO: view não expõe idRepresentant — filtrar por origemNome se necessário
            }
            if (f.getIdDistributor() != null) {
                // TODO: view não expõe idDistributor
            }
            if (f.getCreatedFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), f.getCreatedFrom()));
            }
            if (f.getCreatedTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), f.getCreatedTo()));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    private String serializeItems(List<OrderItemRequest> items) {
        try {
            return jsonMapper.writeValueAsString(items);
        } catch (JacksonException e) {
            throw new BusinessException("Erro ao serializar itens do pedido");
        }
    }

    private Order getOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
    }
}
