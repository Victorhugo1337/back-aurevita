package com.aurevita.api.security;

import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.modules.order.entity.Order;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.*;

class OrderScopeServiceTest {

    private final OrderScopeService scopeService = new OrderScopeService();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void authenticateAdmin() {
        setUser(adminUser());
    }

    @Test
    @DisplayName("ADMIN acessa qualquer pedido")
    void admin_canAccessAnyOrder() {
        Order order = orderWithDistributor(99L);
        assertThatCode(() -> scopeService.assertCanAccess(order)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("DISTRIBUTOR só acessa pedidos do seu idDistributor")
    void distributor_canAccessOwnOrders() {
        setUser(distributorUser(1L));
        assertThatCode(() -> scopeService.assertCanAccess(orderWithDistributor(1L)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("DISTRIBUTOR recebe 403 em pedido de outro distribuidor")
    void distributor_forbiddenOnOtherDistributorOrder() {
        setUser(distributorUser(1L));
        assertThatThrownBy(() -> scopeService.assertCanAccess(orderWithDistributor(2L)))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("escopo");
    }

    @Test
    @DisplayName("REPRESENTANT só acessa pedidos do seu idRepresentant")
    void representant_scope() {
        setUser(representantUser(3L));
        assertThatCode(() -> scopeService.assertCanAccess(orderWithRepresentant(3L)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> scopeService.assertCanAccess(orderWithRepresentant(1L)))
                .isInstanceOf(ForbiddenException.class);
    }

    private void setUser(CustomUserDetails user) {
        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private CustomUserDetails adminUser() {
        return new CustomUserDetails(1L, "admin@aurevita.com", "Admin", "123@Mudar", "ADMIN",
                null, null, null, null);
    }

    private CustomUserDetails distributorUser(long idDistributor) {
        return new CustomUserDetails(7L, "dist@aurevita.com", "Dist", "123@Mudar", "DISTRIBUTOR",
                null, null, idDistributor, null);
    }

    private CustomUserDetails representantUser(long idRepresentant) {
        return new CustomUserDetails(10L, "rep@aurevita.com", "Rep", "123@Mudar", "REPRESENTANT",
                null, null, null, idRepresentant);
    }

    private Order orderWithDistributor(long idDistributor) {
        Order order = new Order();
        order.setId(1L);
        order.setIdDistributor(idDistributor);
        return order;
    }

    private Order orderWithRepresentant(long idRepresentant) {
        Order order = new Order();
        order.setId(2L);
        order.setIdRepresentant(idRepresentant);
        return order;
    }
}
