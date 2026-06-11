package com.aurevita.api.common.order;

import java.util.Map;
import java.util.Set;

public final class OrderStatusHelper {

    public static final int DRAFT = 0;
    public static final int PENDING = 1;
    public static final int APPROVED = 2;
    public static final int REJECTED = 3;
    public static final int SENT = 4;
    public static final int DELIVERED = 5;
    public static final int CANCELLED = 6;

    private static final Map<Integer, String> LABELS = Map.of(
            DRAFT, "RASCUNHO",
            PENDING, "PENDENTE",
            APPROVED, "APROVADO",
            REJECTED, "REPROVADO",
            SENT, "ENVIADO",
            DELIVERED, "ENTREGUE",
            CANCELLED, "CANCELADO"
    );

    private static final Map<String, Integer> ACTION_TO_STATUS = Map.of(
            "APPROVE", APPROVED,
            "REJECT", REJECTED,
            "SEND", SENT,
            "DELIVER", DELIVERED,
            "CANCEL", CANCELLED
    );

    private static final Set<String> VALID_TRANSITIONS = Set.of(
            "1->2", "1->3", "1->6",
            "2->4", "2->6",
            "4->5", "4->6"
    );

    private OrderStatusHelper() {}

    public static String toLabel(Integer status) {
        if (status == null) return null;
        return LABELS.getOrDefault(status, "DESCONHECIDO");
    }

    public static String toApiStatus(Integer status) {
        return switch (status != null ? status : -1) {
            case PENDING -> "PENDING";
            case APPROVED -> "APPROVED";
            case REJECTED -> "REJECTED";
            case SENT -> "SENT";
            case DELIVERED -> "DELIVERED";
            case CANCELLED -> "CANCELLED";
            case DRAFT -> "DRAFT";
            default -> toLabel(status);
        };
    }

    public static int statusForAction(String action) {
        Integer status = ACTION_TO_STATUS.get(action.toUpperCase());
        if (status == null) {
            throw new IllegalArgumentException("Ação inválida: " + action);
        }
        return status;
    }

    public static void assertTransition(int from, int to) {
        String key = from + "->" + to;
        if (!VALID_TRANSITIONS.contains(key)) {
            throw new IllegalArgumentException("Transição inválida: " + toLabel(from) + " → " + toLabel(to));
        }
    }
}
