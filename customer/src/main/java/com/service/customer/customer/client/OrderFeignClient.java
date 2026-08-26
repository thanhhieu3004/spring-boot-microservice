package com.service.customer.customer.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.service.customer.customer.client.dto.OrderDto;

@FeignClient(name = "order-service", url = "http://localhost:/api/order")
public interface OrderFeignClient {
    @GetMapping("/{id}")
    List<OrderDto> findByIdDto(@PathVariable Long id);
}
