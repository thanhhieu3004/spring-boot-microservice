package com.service.reservation.reservation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.service.reservation.reservation.request.ReserveTableRequest;
import com.service.reservation.response.ApiResponse;

@FeignClient(name = "restaurant-service")
public interface RestaurantClient {
    
    @PostMapping("/api/table/reserve")
    public ApiResponse<?> reserveTable(@RequestBody ReserveTableRequest reserveDto);

}
