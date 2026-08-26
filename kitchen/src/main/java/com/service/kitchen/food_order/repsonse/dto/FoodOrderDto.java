package com.service.kitchen.food_order.repsonse.dto;

import java.time.Instant;
import java.util.List;


import com.service.kitchen.food_order.entity.FoodOrderStatus;
import com.service.kitchen.food_order_detail.response.dto.FoodOrderDetailDto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class FoodOrderDto {
    private Long id;

    private FoodOrderStatus status;

    private Long tableId;

    private Long floorId;

    private Long restaurantId;

    private Long orderId;

    private Instant createdAt;

    private Instant updatedAt;

    private List<FoodOrderDetailDto> lDetailDtos;
}
