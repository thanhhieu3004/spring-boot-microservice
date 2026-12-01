package com.service.menu.food.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.menu.food.entity.FoodEntity;
import com.service.menu.food.request.FoodCreateRequest;
import com.service.menu.food.request.FoodUpdateRequest;
import com.service.menu.food.service.FoodService;
import com.service.menu.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
public class FoodController {
    private final FoodService foodService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodEntity>>> getAllFoods() {
        List<FoodEntity> allFoods = foodService.findAll();
        ApiResponse<List<FoodEntity>> response = ApiResponse.<List<FoodEntity>>builder()
                .message("Lấy danh sách tất cả món ăn thành công")
                .body(allFoods)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/without-redis")
    public ResponseEntity<ApiResponse<List<FoodEntity>>> findAllWithoutRedis() {
        List<FoodEntity> allFoods = foodService.findAllWithoutRedis();
        ApiResponse<List<FoodEntity>> response = ApiResponse.<List<FoodEntity>>builder()
                .message("Lấy danh sách tất cả món ăn không sài redis thành công")
                .body(allFoods)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/including-inactive")
    public ResponseEntity<ApiResponse<List<FoodEntity>>> findAllIncludingInactive() {
        ApiResponse<List<FoodEntity>> response = ApiResponse.<List<FoodEntity>>builder()
                .message("Lấy toàn bộ món ăn (kể cả ngừng bán) thành công")
                .body(foodService.findAllIncludingInactive())
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FoodEntity>> createFood(@RequestBody FoodCreateRequest request) {
        try {
            FoodEntity createdFood = foodService.create(request);
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message("Tạo món ăn thành công")
                    .body(createdFood)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FoodEntity>> update(@PathVariable("id") Long foodId, @RequestBody FoodUpdateRequest request) {
        try {
            FoodEntity updatedFood = foodService.update(foodId, request);
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message("Cập nhật món ăn thành công")
                    .body(updatedFood)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<FoodEntity>> deleteFood(@PathVariable Long id) {
        try {
            FoodEntity deletedFood = foodService.deleteFood(id);
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message("Xóa món ăn thành công")
                    .body(deletedFood)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<FoodEntity> response = ApiResponse.<FoodEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/category/{id}")
    public ResponseEntity<ApiResponse<List<FoodEntity>>> getAllFoods(@PathVariable Long id) {
        List<FoodEntity> allFoods = foodService.findByCategoryId(id);
        ApiResponse<List<FoodEntity>> response = ApiResponse.<List<FoodEntity>>builder()
                .message("Lấy danh sách món ăn theo danh mục thành công")
                .body(allFoods)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/active/{foodId}")
    public ResponseEntity<?> active(@PathVariable Long foodId){
        foodService.active(foodId);
        ApiResponse<?> apiResponse = ApiResponse.builder()
                                        .body(null)
                                        .message("ACTIVE thành công")
                                        .build();
        return ResponseEntity.ok(apiResponse);
    }
}
