package com.service.reservation.reservation.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.reservation.reservation.entity.ReserveEntity;
import com.service.reservation.reservation.request.ReserveTableRequest;
import com.service.reservation.reservation.service.ReserveService;
import com.service.reservation.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservation")
@RequiredArgsConstructor
public class ReservationController {
    private final ReserveService reserveService;

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<Boolean>> reserve(@RequestBody ReserveTableRequest request, @RequestHeader("X-User-Id") String userId) {
        try {
            reserveService.reserveTable(request, userId);
            return ResponseEntity.ok(ApiResponse.<Boolean>builder().body(true).message("Đặt bàn thành công").build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse.<Boolean>builder().body(false).message(e.getMessage()).build());
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReserveEntity>>> findAll() {
        List<ReserveEntity> entities = reserveService.findAll();
        return ResponseEntity.ok(ApiResponse.<List<ReserveEntity>>builder().body(entities)
                .message("Lấy danh sách đặt bàn thành công").build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReserveEntity>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<ReserveEntity>builder().body(reserveService.findById(id))
                .message("Lấy thông tin đặt bàn thành công").build());
    }

    @PostMapping("/checkin/{id}")
    public ResponseEntity<ApiResponse<ReserveEntity>> checkinReserve(@PathVariable Long id,
                                                                @RequestHeader("X-User-Id") String userId) {
        try {
            return ResponseEntity.ok(ApiResponse.<ReserveEntity>builder()
                .body(reserveService.checkinReserve(id, userId))
                .message("Checkin bàn thành công")
                .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<ReserveEntity>builder()
                                .body(null)
                                .message(e.getMessage())
                                .build());
        }
    }

    @PostMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<ReserveEntity>> cancelReserve(@PathVariable Long id, 
                                            @RequestHeader("X-User-Id") String userId,
                                            @RequestParam(value = "reason", required = false) String reason) {
        try {
            return ResponseEntity.ok(ApiResponse.<ReserveEntity>builder()
                    .body(reserveService.cancelReserve(id, userId, reason))
                    .message("Hủy đặt bàn thành công")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<ReserveEntity>builder()
                    .body(null)
                    .message(e.getMessage())
                    .build());
        }
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<ReserveEntity>>> findByRestaurantId(@PathVariable Long restaurantId){
        return ResponseEntity.ok(ApiResponse.<List<ReserveEntity>>builder()
                .body(reserveService.findByRestaurantId(restaurantId))
                .message("Lấy danh sách lịch đặt bàn theo nhà hàng thành công")
                .build());
    }

    @GetMapping("/customer/{customerPhone}")
    public ResponseEntity<ApiResponse<List<ReserveEntity>>> findByCustomerPhone(@PathVariable String phone){
        ApiResponse<List<ReserveEntity>> apiResponse = ApiResponse.<List<ReserveEntity>>builder()
                        .body(reserveService.findByCustomerPhone(phone))
                        .message("Lấy danh sách lịch đặt bàn của khách hàng thành công")
                        .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/reserve")
    public ResponseEntity<?> findReservationForReserve(
        @RequestParam("restaurantId") Long restaurantId,
        @RequestParam("floorId") Long floorId
    ){
        ApiResponse<List<ReserveEntity>> apiResponse = ApiResponse.<List<ReserveEntity>>builder()
                                .body(reserveService.findReservationForReserve(restaurantId, floorId))
                                .message("Tìm lịch đặt bàn theo nhà hàng, lầu, trạng thái CONFIRMED thành công")
                                .build();
        return ResponseEntity.ok(apiResponse);
    
    }

    @DeleteMapping("/reserve/checkin")
    public ResponseEntity<?> deleteCheckedInReservations(@RequestBody List<Long> ids){
        ApiResponse<?> apiResponse = ApiResponse.builder()
                        .body(reserveService.deleteCheckedInReservations(ids))
                        .message("Xóa các lịch đặt bàn đã checkin thành công")
                        .build();
        return ResponseEntity.ok(apiResponse);
    }
}
