package com.service.customer.customer.client.dto;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class OrderDto {
    private Long id;
    private String status;
    private Instant createdAt;
    private String customerPhone;
    private String customerName;
    private List<OrderDetailDto> lDetailDtos;
}
