package com.aurevita.api.modules.order.service;

import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.common.exception.BusinessException;
import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.order.entity.Order;
import com.aurevita.api.modules.order.mapper.OrderMapper;
import com.aurevita.api.modules.order.repository.OrderRepository;
import com.aurevita.api.modules.order.repository.VwOrderSummaryRepository;
import tools.jackson.databind.json.JsonMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock VwOrderSummaryRepository summaryRepository;
    @Mock OrderMapper mapper;
    @Mock EntityManager entityManager;
    @Mock JsonMapper jsonMapper;

    @InjectMocks OrderService service;

    private Order pendingOrder;

    @BeforeEach
    void setUp() {
        pendingOrder = new Order();
        pendingOrder.setId(1L);
        pendingOrder.setStatus("PENDING");
        pendingOrder.setSend(false);
        pendingOrder.setPaid(false);
        pendingOrder.setTotal(BigDecimal.TEN);
    }

    @Test
    @DisplayName("Aprovar pedido PENDING muda status para APPROVED")
    void approve_whenPending_changesStatusToApproved() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.approve(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo("APPROVED");
        assertThat(pendingOrder.getApprovedAt()).isNotNull();
        verify(orderRepository).save(pendingOrder);
    }

    @Test
    @DisplayName("Transição inválida lança BusinessException")
    void changeStatus_invalidTransition_throwsBusinessException() {
        pendingOrder.setStatus("DELIVERED");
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
    @DisplayName("Rejeitar pedido PENDING muda status para REJECTED")
    void reject_whenPending_changesStatusToRejected() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.reject(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo("REJECTED");
        assertThat(pendingOrder.getRejectedAt()).isNotNull();
    }

    @Test
    @DisplayName("Cancelar pedido APPROVED muda status para CANCELLED")
    void cancel_whenApproved_changesStatusToCancelled() {
        pendingOrder.setStatus("APPROVED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.cancel(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("Enviar pedido APPROVED muda status para SENT e seta send=true")
    void send_whenApproved_changesStatusAndSetsSendFlag() {
        pendingOrder.setStatus("APPROVED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.send(1L);

        assertThat(pendingOrder.getStatus()).isEqualTo("SENT");
        assertThat(pendingOrder.getSend()).isTrue();
        assertThat(pendingOrder.getSentAt()).isNotNull();
    }
}
