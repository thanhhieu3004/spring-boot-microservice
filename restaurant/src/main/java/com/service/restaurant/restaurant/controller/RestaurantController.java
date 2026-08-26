package com.service.restaurant.restaurant.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.restaurant.response.ApiResponse;
import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.request.RestaurantCreateRequest;
import com.service.restaurant.restaurant.request.RestaurantUpdateRequest;
import com.service.restaurant.restaurant.service.RestaurantService;
import com.service.restaurant.restaurant_status.service.RestaurantStatusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/restaurant")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;
    private final RestaurantStatusService restaurantStatusService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<RestaurantEntity>builder()
                .body(restaurantService.getById(id))
                .message("Lấy thông tin nhà hàng thành công")
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable Long id) {
        restaurantStatusService.updateStatusRestaurant(id, "INACTIVE");
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Inactive nhà hàng thành công")
                .body(null)
                .build());
    }

    @PostMapping
    public ResponseEntity<?> createRestaurant(@RequestBody RestaurantCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.<RestaurantEntity>builder()
                .body(restaurantService.create(request))
                .message("Tạo nhà hàng thành công")
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRestaurant(@PathVariable Long id, @RequestBody RestaurantUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.<RestaurantEntity>builder()
                .body(restaurantService.update(id, request))
                .message("Cập nhật nhà hàng thành công")
                .build());
    }

    @GetMapping
    public ResponseEntity<?> findAllRestaurant() {
        return ResponseEntity.ok(ApiResponse.<List<RestaurantEntity>>builder()
                .body(restaurantService.findAll())
                .message("Lấy danh sách nhà hàng thành công")
                .build());
    }

    @PutMapping("/active/{id}")
    public ResponseEntity<?> active(@PathVariable Long id) {
        restaurantStatusService.updateStatusRestaurant(id, "ACTIVE");
        return ResponseEntity.ok(ApiResponse.<RestaurantEntity>builder()
                .body(null)
                .message("Active nhà hàng thành công")
                .build());
    }


}
