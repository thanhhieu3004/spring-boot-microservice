package com.service.customer.loyalty_point.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoyaltyPointCreateRequest {
    private Long customerId;
    private int point;
    private Long orderId;
    private Long invoiceId;
    private String reason;
}
