package com.service.payment.invoice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.service.payment.invoice.request.OrderDto;

@FeignClient(name = "order-service")
public interface OrderClient {
    @GetMapping("/api/order/pay")
    public List<OrderDto> getOrderPendingByTable(@RequestParam Long tableId, @RequestParam Long restaurantId,
            @RequestParam Long floorId);
}
