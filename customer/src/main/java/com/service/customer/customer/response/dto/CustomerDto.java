package com.service.customer.customer.response.dto;

import java.time.Instant;
import java.util.List;

import com.service.customer.customer.client.dto.OrderDto;
import com.service.customer.loyalty_point.dto.LoyaltyPointDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDto {
    private String fullName;
    private String phone;
    private Instant createdAt;
    private Long id;
    private String status;
    private List<LoyaltyPointDto> LoyaltyPointDtos;
    private List<OrderDto> orderDtos;
}
