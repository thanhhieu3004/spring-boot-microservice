package com.service.restaurant.floor.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class FloorCreateRequest {
    private int index;
    private Long restaurantId;
}
