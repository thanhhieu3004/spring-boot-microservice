package com.service.payment.transaction.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class DirectRequest {
    private List<Long> orderId;
    private String customerPhone;
    private String customerName;

}
