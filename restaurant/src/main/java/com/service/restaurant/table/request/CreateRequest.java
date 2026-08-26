package com.service.restaurant.table.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRequest {
    private Long floorId;
    private Long restaurantId;
    private int index;
    private String qrCode;
    private int maxPerson;
}
