package com.service.order.order.entity;

import java.util.Set;

public enum OrderStatus {
    WAIT_CONFIRM, COOKING, COOKED, PENDING, COMPLETED;

    public Set<OrderStatus> nextValidStatuses() {
        return switch (this) {
            case WAIT_CONFIRM -> Set.of(COOKING);
            case COOKING -> Set.of(COOKED);
            case COOKED -> Set.of(PENDING);
            case PENDING -> Set.of(COMPLETED);
            case COMPLETED -> Set.of();
        };
    }

    public Boolean canTransitionTo(OrderStatus status) {
        return this.nextValidStatuses().contains(status);
    }
}
