package com.service.reservation.reservation.response;

import java.time.Instant;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReserveResponse {
    private Long customerId;
    private Long restaurantId;
    private Long tableId;
    private Long timeSlotId;
    private Instant reservationDate;
    private int numberOfGuest;
    private String note;
    private String status;
}
