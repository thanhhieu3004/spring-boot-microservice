package com.service.order.order_detail.entity;

import java.util.Set;

public enum OrderDetailStatus {
    WAIT_CONFIRM, COOKING, COOKED, SOLD_OUT;
    
    public Set<OrderDetailStatus> nextValidStatuses() {
        return switch (this) {
            case WAIT_CONFIRM -> Set.of(COOKING);
            case COOKING -> Set.of(COOKED, SOLD_OUT);
            case COOKED, SOLD_OUT -> Set.of();
        };
    }

    public Boolean canTransitionTo(OrderDetailStatus status){
        return this.nextValidStatuses().contains(status);
    }
}
