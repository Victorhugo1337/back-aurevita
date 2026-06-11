package com.aurevita.api.security;

import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.entity.VwOrderSummary;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class OrderScopeService {

    public boolean isAdmin() {
        return SecurityUtils.hasRole("ADMIN");
    }

    public void assertCanAccess(Order order) {
        if (!canAccess(order)) {
            throw new ForbiddenException("Pedido fora do seu escopo de acesso");
        }
    }

    public boolean canAccess(Order order) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || isAdmin()) {
            return true;
        }
        return matchesScope(user, order);
    }

    public Specification<VwOrderSummary> viewScopeSpec() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || isAdmin()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> {
            Subquery<Long> sq = query.subquery(Long.class);
            Root<Order> orderRoot = sq.from(Order.class);
            sq.select(orderRoot.get("id"));
            sq.where(scopePredicates(user, orderRoot, cb));
            return root.get("orderId").in(sq);
        };
    }

    public Specification<Order> orderScopeSpec() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || isAdmin()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> scopePredicates(user, root, cb);
    }

    private Predicate scopePredicates(CustomUserDetails user, Root<Order> root,
                                      jakarta.persistence.criteria.CriteriaBuilder cb) {
        return switch (user.getType()) {
            case "SENIOR" -> cb.equal(root.get("idSeniorDirector"), user.getIdSeniorDirector());
            case "DIRECTOR" -> cb.equal(root.get("idDirector"), user.getIdDirector());
            case "DISTRIBUTOR" -> cb.equal(root.get("idDistributor"), user.getIdDistributor());
            case "REPRESENTANT" -> cb.equal(root.get("idRepresentant"), user.getIdRepresentant());
            default -> cb.disjunction();
        };
    }

    private boolean matchesScope(CustomUserDetails user, Order order) {
        return switch (user.getType()) {
            case "SENIOR" -> user.getIdSeniorDirector() != null
                    && user.getIdSeniorDirector().equals(order.getIdSeniorDirector());
            case "DIRECTOR" -> user.getIdDirector() != null
                    && user.getIdDirector().equals(order.getIdDirector());
            case "DISTRIBUTOR" -> user.getIdDistributor() != null
                    && user.getIdDistributor().equals(order.getIdDistributor());
            case "REPRESENTANT" -> user.getIdRepresentant() != null
                    && user.getIdRepresentant().equals(order.getIdRepresentant());
            default -> false;
        };
    }
}
