package com.service.restaurant.kafka.event;

import java.util.List;

import com.service.restaurant.table.request.DetailTable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationSendEvent {
    private String phone;
    private Long restaurantId;
    private List<DetailTable> detailTables;
}
