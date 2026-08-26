package com.service.restaurant.restaurant.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class RestaurantUpdateRequest {
    private String name;

    private String address;

    private String phone;
}
