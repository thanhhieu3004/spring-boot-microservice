package com.service.order.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.service.order.payment.client.dto.PartialRefundRequest;
import com.service.order.payment.client.dto.RefundResponse;
import com.service.order.response.ApiResponse;

@FeignClient(name = "payment")
public interface PaymentRefundClient {

    @PostMapping("/api/payment/refund/partial")
    ApiResponse<RefundResponse> refundPartial(@RequestBody PartialRefundRequest request);
}
