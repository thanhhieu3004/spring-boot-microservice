package com.service.kitchen.food_order.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.kitchen.food_order.repsonse.dto.FoodOrderDto;
import com.service.kitchen.food_order.service.FoodOrderService;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.response.ApiResponse;

import lombok.RequiredArgsConstructor;

/**
 * FoodOrderController
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/food-order")
public class FoodOrderController {
    private final FoodOrderService service;

    @PostMapping("/detail/cook")
    public ResponseEntity<?> cookFood(@RequestParam Long foodOrderId,
                                        @RequestParam Long foodId,
                                        @RequestParam Long orderId){
        try {
            ApiResponse<FoodOrderDetailEntity> apiResponse = ApiResponse.<FoodOrderDetailEntity>builder()
                                        .body(service.cookFood(foodOrderId, foodId, orderId))
                                        .message("Món ăn đã nấu xong")
                                        .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<Boolean> apiResponse = ApiResponse.<Boolean>builder()
                                    .body(false)
                                    .message(e.getMessage())
                                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @PostMapping("/detail/sold-out")
    public ResponseEntity<?> soldOutFood(@RequestParam Long foodOrderId,
                                        @RequestParam Long foodId,
                                        @RequestParam Long orderId){
        try {
            ApiResponse<FoodOrderDetailEntity> apiResponse = ApiResponse.<FoodOrderDetailEntity>builder()
                                        .body(service.soldOutFood(foodOrderId, foodId, orderId))
                                        .message("Cập nhật trạng thái hết món thành công")
                                        .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<Boolean> apiResponse = ApiResponse.<Boolean>builder()
                                    .body(false)
                                    .message(e.getMessage())
                                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<?> findByRestaurantId(@PathVariable Long restaurantId){
        ApiResponse<List<FoodOrderDto>> apiResponse = ApiResponse.<List<FoodOrderDto>>builder()
                                        .body(service.findByRestaurantId(restaurantId))
                                        .message("Lấy danh sách đơn bếp theo nhà hàng thành công")
                                        .build();
        return ResponseEntity.ok(apiResponse);
    }
    
}
