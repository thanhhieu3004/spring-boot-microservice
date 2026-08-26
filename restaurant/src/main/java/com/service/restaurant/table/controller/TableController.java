package com.service.restaurant.table.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.restaurant.response.ApiResponse;
import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.request.CreateRequest;
import com.service.restaurant.table.request.TableUpdateRequest;
import com.service.restaurant.table.response.TableDto;
import com.service.restaurant.table.service.TableService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/table")
@RequiredArgsConstructor
public class TableController {
    private final TableService tableService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TableEntity>>> findByRestaurantIdAndFloorId(
        @RequestParam("restaurantId") Long restaurantId,
        @RequestParam("floorId") Long floorId
    ) {
        List<TableEntity> list = tableService.findByRestaurantIdAndFloorId(restaurantId, floorId);
        return ResponseEntity.ok(ApiResponse.<List<TableEntity>>builder()
                .body(list)
                .message("Lấy danh sách bàn theo nhà hàng và lầu thành công")
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TableEntity>> getById(@PathVariable Long id) {
        try {
            TableEntity table = tableService.getById(id);
            return ResponseEntity
                    .ok(ApiResponse.<TableEntity>builder().body(table).message("Lấy thông tin bàn").build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.<TableEntity>builder()
                            .message(e.getMessage())
                            .build());
        }

    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateRequest createRequest) {
        try {
            TableEntity tableEntity = tableService.create(createRequest);
            return ResponseEntity.ok(ApiResponse.<TableEntity>builder()
                                                .body(tableEntity)
                                                .message("Tạo bàn thành công")
                                                .build());
        } catch (Exception e) {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                                        .body(null)
                                        .message(e.getMessage())
                                        .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/qrCode/{qrCode}") // hiển thị thông tin bàn ở khách hàng
    public ResponseEntity<?> findByQrCode(@PathVariable String qrCode){
        ApiResponse<TableDto> apiResponse = ApiResponse.<TableDto>builder() 
                                            .body(tableService.findByQrCode(qrCode))
                                            .message("Lấy thông tin bàn thành công")
                                            .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<TableEntity>>> findAll() {
        List<TableEntity> list = tableService.findAll();
        return ResponseEntity.ok(ApiResponse.<List<TableEntity>>builder()
                .body(list)
                .message("Lấy danh sách tất cả bàn thành công công")
                .build());
    }

    @PostMapping("/empty")
    public ResponseEntity<?> empty(
        @RequestParam("restaurantId") Long restaurantId,
        @RequestParam("floorId") Long floorId,
        @RequestParam("tableId") Long tableID
    ){
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                            .body(tableService.empty(restaurantId, floorId, tableID))
                            .message("EMPTY bàn thành công")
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

    @PostMapping("/block")
    public ResponseEntity<?> block(
        @RequestParam("tableId") Long tableId
    ){
        ApiResponse<?> apiResponse = ApiResponse.builder()
                            .body(tableService.block(tableId))
                            .message("BLOCK bàn thành công")
                            .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody TableUpdateRequest request){
        ApiResponse<?> apiResponse = ApiResponse.builder()
                                    .body(tableService.update(request))
                                    .message("Cập nhật bàn ăn thành công")
                                    .build();
        return ResponseEntity.ok(apiResponse);
    }

}
