package com.service.kitchen.food_order_detail.entity;

import java.util.Set;

public enum DetailStatus {
    WAITING, SOLD_OUT, COOKED;
    
    public Set<DetailStatus> nextValidStatuses() {
        return switch (this) {
            case WAITING -> Set.of(SOLD_OUT, COOKED);
            case COOKED, SOLD_OUT -> Set.of();
        };
    }

    public Boolean canTransitionTo(DetailStatus status){
        return this.nextValidStatuses().contains(status);
    }
}
