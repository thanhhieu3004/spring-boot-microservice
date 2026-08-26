package com.service.restaurant.table.response;

import java.time.Instant;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class TableDto {
    private Long id;

    private Long restaurantId;

    private String restaurantAddress;

    private Long floorId;

    private int index;

    private String qrCode;

    private String status;

    private Instant createdAt;

    private Instant updatedAt;

    private int maxPerson;

    private String restaurantName;

    private int floorIndex;
}
