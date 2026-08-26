package com.service.order.order.response.dto;

import java.time.Instant;
import java.util.List;

import com.service.order.order_detail.response.dto.OrderDetailDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Builder @Data
public class OrderDto {
    private Long id;
    private String status;
    private Long restaurantId;
    private Long floorId;
    private Long tableId;
    private String customerPhone;
    private String customerName;
    private Instant createdAt;
    private List<OrderDetailDto> orderDetailDtos;
}
