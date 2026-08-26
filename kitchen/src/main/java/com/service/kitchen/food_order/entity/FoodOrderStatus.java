package com.service.kitchen.food_order.entity;


public enum FoodOrderStatus {
    WAITING, COMPLETED;
    
    public FoodOrderStatus nextValidStatuses() {
        return switch (this) {
            case WAITING -> COMPLETED;
            case COMPLETED -> null;
        };
    }

    public Boolean canTransitionTo(FoodOrderStatus status){
        return this.nextValidStatuses().equals(status);
    }
}
