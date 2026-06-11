package com.aurevita.api.common.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class OrderStatusHelperTest {

    @Test
    @DisplayName("Converte código numérico para label do banco")
    void toLabel_returnsPortugueseLabel() {
        assertThat(OrderStatusHelper.toLabel(1)).isEqualTo("PENDENTE");
        assertThat(OrderStatusHelper.toLabel(2)).isEqualTo("APROVADO");
    }

    @Test
    @DisplayName("Converte código numérico para status da API")
    void toApiStatus_returnsEnglishCode() {
        assertThat(OrderStatusHelper.toApiStatus(2)).isEqualTo("APPROVED");
        assertThat(OrderStatusHelper.toApiStatus(1)).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("PENDENTE → APROVADO é transição válida")
    void assertTransition_pendingToApproved_isValid() {
        assertThatCode(() ->
                OrderStatusHelper.assertTransition(OrderStatusHelper.PENDING, OrderStatusHelper.APPROVED))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("ENTREGUE → APROVADO é transição inválida")
    void assertTransition_deliveredToApproved_throws() {
        assertThatThrownBy(() ->
                OrderStatusHelper.assertTransition(OrderStatusHelper.DELIVERED, OrderStatusHelper.APPROVED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Transição inválida");
    }

    @Test
    @DisplayName("Ação APPROVE mapeia para status APROVADO")
    void statusForAction_approve() {
        assertThat(OrderStatusHelper.statusForAction("APPROVE")).isEqualTo(OrderStatusHelper.APPROVED);
    }
}
