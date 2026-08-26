package com.service.payment.transaction.entity;

import java.util.Set;

public enum TransactionStatus {
    PENDING, PAID, UNPAID;
    
    public Set<TransactionStatus> nextValidStatuses() {
        return switch (this) {
            case PENDING -> Set.of(PAID, UNPAID);
            case PAID, UNPAID -> Set.of();
        };
    }

    public Boolean canTransitionTo(TransactionStatus status){
        return this.nextValidStatuses().contains(status);
    }
}
