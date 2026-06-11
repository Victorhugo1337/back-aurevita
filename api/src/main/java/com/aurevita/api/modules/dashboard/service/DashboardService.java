package com.aurevita.api.modules.dashboard.service;

import com.aurevita.api.common.order.OrderStatusHelper;
import com.aurevita.api.modules.dashboard.dto.DashboardSummaryResponse;
import com.aurevita.api.modules.dashboard.dto.TopProductResponse;
import com.aurevita.api.modules.distributor.repository.DistributorRepository;
import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.movement.mapper.MovementMapper;
import com.aurevita.api.modules.movement.repository.MovementRepository;
import com.aurevita.api.modules.product.repository.ProductRepository;
import com.aurevita.api.modules.order.dto.OrderFilterRequest;
import com.aurevita.api.modules.order.dto.OrderSummaryResponse;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.repository.OrderRepository;
import com.aurevita.api.modules.order.service.OrderService;
import com.aurevita.api.modules.representant.repository.RepresentantRepository;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.MovementScopeService;
import com.aurevita.api.security.OrderScopeService;
import com.aurevita.api.security.SecurityUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final OrderRepository orderRepository;
    private final OrderScopeService scopeService;
    private final OrderService orderService;
    private final DistributorRepository distributorRepository;
    private final RepresentantRepository representantRepository;
    private final EntityManager entityManager;
    private final MovementRepository movementRepository;
    private final MovementScopeService movementScopeService;
    private final MovementMapper movementMapper;
    private final ProductRepository productRepository;

    public DashboardSummaryResponse getSummary() {
        Specification<Order> scope = scopeService.orderScopeSpec();
        long total = orderRepository.count(scope);
        long pending = countByStatus(scope, OrderStatusHelper.PENDING);
        long approved = countByStatus(scope, OrderStatusHelper.APPROVED);
        long sent = countByStatus(scope, OrderStatusHelper.SENT);
        long delivered = countByStatus(scope, OrderStatusHelper.DELIVERED);
        BigDecimal revenue = sumRevenue(scope);

        OrderFilterRequest filter = new OrderFilterRequest();
        filter.setPage(0);
        filter.setSize(5);
        List<OrderSummaryResponse> recentOrders = orderService.findAll(filter).getContent();

        return DashboardSummaryResponse.builder()
                .totalOrders(total)
                .pendingOrders(pending)
                .approvedOrders(approved)
                .sentOrders(sent)
                .deliveredOrders(delivered)
                .revenue(revenue)
                .totalClients(countClients())
                .topProducts(findTopProducts())
                .recentOrders(recentOrders)
                .recentMovements(findRecentMovements())
                .build();
    }

    private List<MovementResponse> findRecentMovements() {
        return movementRepository.findAll(
                        movementScopeService.scopeSpec(),
                        PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(m -> {
                    MovementResponse base = movementMapper.toResponse(m);
                    String productName = productRepository.findById(m.getIdProduct())
                            .map(p -> p.getTitle())
                            .orElse(null);
                    return MovementResponse.builder()
                            .id(base.getId())
                            .idProduct(base.getIdProduct())
                            .productName(productName)
                            .idRepresentant(base.getIdRepresentant())
                            .idDistributor(base.getIdDistributor())
                            .type(base.getType())
                            .quantity(base.getQuantity())
                            .price(base.getPrice())
                            .group(base.getGroup())
                            .description(base.getDescription())
                            .manual(base.getManual())
                            .createdAt(base.getCreatedAt())
                            .build();
                })
                .getContent();
    }

    private long countByStatus(Specification<Order> scope, int status) {
        Specification<Order> spec = scope.and(
                (root, query, cb) -> cb.equal(root.get("status"), status));
        return orderRepository.count(spec);
    }

    private BigDecimal sumRevenue(Specification<Order> scope) {
        Specification<Order> spec = scope.and((root, query, cb) ->
                cb.not(root.get("status").in(
                        OrderStatusHelper.CANCELLED, OrderStatusHelper.REJECTED, OrderStatusHelper.DRAFT)));
        return orderRepository.findAll(spec).stream()
                .map(Order::getTotal)
                .filter(t -> t != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long countClients() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || scopeService.isAdmin()) {
            return distributorRepository.count() + representantRepository.count();
        }
        return switch (user.getType()) {
            case "DISTRIBUTOR" -> user.getIdDistributor() != null
                    ? representantRepository.countByIdDistributor(user.getIdDistributor())
                    : 0L;
            case "SENIOR", "DIRECTOR" -> representantRepository.count();
            default -> 0L;
        };
    }

    @SuppressWarnings("unchecked")
    private List<TopProductResponse> findTopProducts() {
        String scopeSql = buildTopProductsScopeSql();
        Query query = entityManager.createNativeQuery("""
                SELECT TOP 5 oi.idProduct, p.title,
                       SUM(oi.quantity) AS qty, SUM(oi.total) AS rev
                FROM order_items oi
                INNER JOIN orders o ON o.id = oi.idOrder AND o.deleted = 0
                INNER JOIN products p ON p.id = oi.idProduct AND p.deleted = 0
                WHERE oi.deleted = 0
                """ + scopeSql + """
                GROUP BY oi.idProduct, p.title
                ORDER BY rev DESC
                """);

        bindTopProductsScope(query);
        List<Object[]> rows = query.getResultList();
        return rows.stream()
                .map(row -> TopProductResponse.builder()
                        .productId(((Number) row[0]).longValue())
                        .name((String) row[1])
                        .quantitySold(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO)
                        .revenue(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                        .build())
                .toList();
    }

    private String buildTopProductsScopeSql() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || scopeService.isAdmin()) {
            return " ";
        }
        return switch (user.getType()) {
            case "SENIOR" -> " AND o.idSeniorDirector = :scopeId ";
            case "DIRECTOR" -> " AND o.idDirector = :scopeId ";
            case "DISTRIBUTOR" -> " AND o.idDistributor = :scopeId ";
            case "REPRESENTANT" -> " AND o.idRepresentant = :scopeId ";
            default -> " AND 1 = 0 ";
        };
    }

    private void bindTopProductsScope(Query query) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || scopeService.isAdmin()) {
            return;
        }
        Long scopeId = switch (user.getType()) {
            case "SENIOR" -> user.getIdSeniorDirector();
            case "DIRECTOR" -> user.getIdDirector();
            case "DISTRIBUTOR" -> user.getIdDistributor();
            case "REPRESENTANT" -> user.getIdRepresentant();
            default -> null;
        };
        if (scopeId != null) {
            query.setParameter("scopeId", scopeId);
        }
    }
}
