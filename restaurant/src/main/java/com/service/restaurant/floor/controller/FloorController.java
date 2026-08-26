package com.service.restaurant.floor.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.restaurant.floor.entity.FloorEntity;
import com.service.restaurant.floor.request.FloorCreateRequest;
import com.service.restaurant.floor.service.FloorService;
import com.service.restaurant.response.ApiResponse;
import com.service.restaurant.restaurant_status.service.RestaurantStatusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/floor")
@RequiredArgsConstructor
public class FloorController {
    private final FloorService floorService;
    private final RestaurantStatusService restaurantStatusService;

    @GetMapping("/restaurant")
    public ResponseEntity<?> findByRestaurantId(@RequestParam Long restaurantId){
        return ResponseEntity.ok(ApiResponse.<List<FloorEntity>>builder()
            .message("Lấy danh sách lầu theo nhà hàng thành công")
            .body(floorService.findByRestaurantId(restaurantId))
            .build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody FloorCreateRequest request){
        try {
            FloorEntity floorEntity = floorService.create(request);
            return ResponseEntity.ok(ApiResponse.<FloorEntity>builder()
                .message("Tạo lầu thành công")
                .body(floorEntity)
                .build());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.builder()
                .message(e.getMessage())
                .build());
        }
    }

    @DeleteMapping
    public ResponseEntity<?> delete(@RequestParam Long restaurantId, @RequestParam Long floorId){
        restaurantStatusService.updateStatusFloor(restaurantId, floorId, "INACTIVE");
            return ResponseEntity.ok(ApiResponse.<FloorEntity>builder()
                .message("INACTIVE lầu thành công")
                .body(null)
                .build());
    }

    @GetMapping()
    public ResponseEntity<?> findAll(){
        return ResponseEntity.ok(ApiResponse.<List<FloorEntity>>builder()
            .message("Lấy danh sách lầu thành công")
            .body(floorService.findAll())
            .build());
    }

    @PostMapping("/active")
    public ResponseEntity<?> active(
        @RequestParam("restaurantId") Long restaurantId,
        @RequestParam("floorId") Long floorId
    ){
        try {
            restaurantStatusService.updateStatusFloor(restaurantId, floorId, "ACTIVE");
            ApiResponse<?> apiResponse = ApiResponse.builder()
                                .body(null)
                                .message("ACTIVE lầu thành công")
                                .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
             ApiResponse<?> apiResponse = ApiResponse.builder()
                                .body(null)
                                .message(e.getMessage())
                                .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }
}
