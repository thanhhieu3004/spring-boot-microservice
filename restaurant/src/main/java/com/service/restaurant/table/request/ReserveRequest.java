package com.service.restaurant.table.request;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReserveRequest {
    private String customerPhone;
    private String customerName;
    private Long restaurantId;
    private Long floorId;
    private Long tableId;
    private int numberOfGuests;
}
