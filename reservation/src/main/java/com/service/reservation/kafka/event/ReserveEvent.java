package com.service.reservation.kafka.event;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ReserveEvent {
    private List<Long> reserveIdList;
    private String phone;
}
