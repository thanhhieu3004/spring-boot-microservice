package com.service.reservation.reservation.entity;

import java.util.Set;

public enum ReserveStatus {
    CONFIRMED, CHECKED_IN, CANCELLED;

    public Set<ReserveStatus> nextValidStatus(){
        return switch (this) {
            case CONFIRMED -> Set.of(CHECKED_IN, CANCELLED);
            case CANCELLED, CHECKED_IN -> Set.of();
        };
    }

    public Boolean canTransitionTo(ReserveStatus reservationStatus){
        return this.nextValidStatus().contains(reservationStatus);
    }
}
