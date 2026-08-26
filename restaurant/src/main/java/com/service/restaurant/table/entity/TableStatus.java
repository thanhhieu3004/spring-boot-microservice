package com.service.restaurant.table.entity;

import java.util.Set;

public enum TableStatus {
    EMPTY, OCCUPIED, DIRTY, BLOCKED;

    // Định nghĩa danh sách các trạng thái KẾ TIẾP hợp lệ cho từng trạng thái hiện tại
    public Set<TableStatus> nextValidStatuses() {
        return switch (this) {
            case EMPTY -> Set.of(OCCUPIED, BLOCKED, EMPTY);
            case OCCUPIED -> Set.of(DIRTY, BLOCKED, EMPTY);
            case DIRTY -> Set.of(EMPTY, BLOCKED);
            case BLOCKED -> Set.of(EMPTY);
        };
    }

    public boolean canTransitionTo(TableStatus nextStatus) {
        return this.nextValidStatuses().contains(nextStatus);
    }
}
