package com.aurevita.api.modules.order.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.common.order.OrderStatusHelper;
import com.aurevita.api.modules.order.dto.OrderResponse;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.mapper.OrderMapper;
import com.aurevita.api.modules.order.repository.OrderItemRepository;
import com.aurevita.api.modules.order.repository.OrderRepository;
import com.aurevita.api.modules.order.repository.VwOrderSummaryRepository;
import com.aurevita.api.modules.product.repository.ProductRepository;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.OrderScopeService;
import tools.jackson.databind.json.JsonMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock OrderItemRepository orderItemRepository;
    @Mock ProductRepository productRepository;
    @Mock VwOrderSummaryRepository summaryRepository;
    @Mock OrderMapper mapper;
    @Mock OrderScopeService scopeService;
    @Mock EntityManager entityManager;
    @Mock JsonMapper jsonMapper;

    @InjectMocks OrderService service;

    private Order pendingOrder;

    @BeforeEach
    void setUp() {
        pendingOrder = new Order();
        pendingOrder.setId(1L);
        pendingOrder.setStatus(OrderStatusHelper.PENDING);
        pendingOrder.setSend(false);
        pendingOrder.setPaid(false);
        pendingOrder.setTotal(BigDecimal.TEN);

        doNothing().when(scopeService).assertCanAccess(any());
        when(scopeService.isAdmin()).thenReturn(true);
        authenticateAdmin();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Aprovar pedido PENDENTE muda status para APROVADO")
    void approve_whenPending_changesStatusToApproved() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.findByIdOrder(1L)).thenReturn(List.of());
        when(mapper.toResponse(any())).thenReturn(OrderResponse.builder().id(1L).build());

        service.approve(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatusHelper.APPROVED);
        verify(scopeService).assertCanAccess(pendingOrder);
        verify(orderRepository).save(pendingOrder);
    }

    @Test
    @DisplayName("Transição inválida lança BusinessException")
    void changeStatus_invalidTransition_throwsBusinessException() {
        pendingOrder.setStatus(OrderStatusHelper.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> service.approve(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Transição inválida");
    }

    @Test
    @DisplayName("Pedido não encontrado lança ResourceNotFoundException")
    void findById_notFound_throwsResourceNotFoundException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Pedido fora do escopo propaga ForbiddenException")
    void findById_outOfScope_throwsForbidden() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        doThrow(new ForbiddenException("Pedido fora do seu escopo de acesso"))
                .when(scopeService).assertCanAccess(pendingOrder);

        assertThatThrownBy(() -> service.findById(1L))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("Rejeitar pedido PENDENTE muda status para REPROVADO")
    void reject_whenPending_changesStatusToRejected() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.findByIdOrder(1L)).thenReturn(List.of());
        when(mapper.toResponse(any())).thenReturn(OrderResponse.builder().id(1L).build());

        service.reject(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatusHelper.REJECTED);
    }

    @Test
    @DisplayName("Enviar pedido APROVADO muda status para ENVIADO e seta send=true")
    void send_whenApproved_changesStatusAndSetsSendFlag() {
        pendingOrder.setStatus(OrderStatusHelper.APPROVED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.findByIdOrder(1L)).thenReturn(List.of());
        when(mapper.toResponse(any())).thenReturn(OrderResponse.builder().id(1L).build());

        service.send(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo(OrderStatusHelper.SENT);
        assertThat(pendingOrder.getSend()).isTrue();
    }

    private void authenticateAdmin() {
        CustomUserDetails admin = new CustomUserDetails(
                1L, "admin@aurevita.com", "Admin", "123@Mudar", "ADMIN",
                null, null, null, null);
        var auth = new UsernamePasswordAuthenticationToken(admin, null, admin.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
