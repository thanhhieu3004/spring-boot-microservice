package com.service.kitchen.food_order.entity;


public enum FoodOrderStatus {
    WAITING, COMPLETED;

    public java.util.Set<FoodOrderStatus> nextValidStatuses() {
        return switch (this) {
            case WAITING -> java.util.Set.of(COMPLETED);
            case COMPLETED -> java.util.Set.of();
        };
    }

    public Boolean canTransitionTo(FoodOrderStatus status) {
        return nextValidStatuses().contains(status);
    }
}
