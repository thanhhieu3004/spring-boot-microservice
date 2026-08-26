package com.service.reservation.reservation.request;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveTableRequest {
    private Long restaurantId;
    private Long floorId;
    private Long tableId;
    private int numberOfGuests;
    private Instant checkin;
    private String customerPhone;
    private String customerName;
    private String note;
}
