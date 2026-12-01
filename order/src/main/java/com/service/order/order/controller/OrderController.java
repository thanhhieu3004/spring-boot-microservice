package com.service.order.order.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.order.order.entity.OrderStatus;
import com.service.order.order.request.OrderCreateRequest;
import com.service.order.order.request.OrderUpdateRequest;
import com.service.order.order.response.dto.OrderDto;
import com.service.order.order.service.OrderService;
import com.service.order.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PutMapping()
    public ResponseEntity<ApiResponse<OrderDto>> update(@RequestBody OrderUpdateRequest request) {
        try {
            ApiResponse<OrderDto> apiResponse = ApiResponse.<OrderDto>builder()
                    .body(service.update(request))
                    .message("Cập nhật đơn món thành công")
                    .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<OrderDto> apiResponse = ApiResponse.<OrderDto>builder()
                    .body(null)
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderDto>> create(@RequestBody OrderCreateRequest request) {
        try {
            OrderDto entity = service.create(request);
            ApiResponse<OrderDto> response = ApiResponse.<OrderDto>builder()
                    .message("Đặt món thành công")
                    .body(entity)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<OrderDto> response = ApiResponse.<OrderDto>builder()
                    .message(e.getMessage()).body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderDto>>> findAllDto() {
        List<OrderDto> orders = service.findAllDto();
        ApiResponse<List<OrderDto>> response = ApiResponse.<List<OrderDto>>builder()
                .message("Lấy danh sách đơn hàng thành công")
                .body(orders)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDto>> findByIdDto(@PathVariable Long id) {
        OrderDto entity = service.findByIdDto(id);
        ApiResponse<OrderDto> response = ApiResponse.<OrderDto>builder()
                .message("Lấy thông tin đơn hàng thành công")
                .body(entity)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> delete(@PathVariable Long id) {
        try {
            service.delete(id);
            ApiResponse<Boolean> response = ApiResponse.<Boolean>builder()
                    .message("Hủy đơn hàng thành công")
                    .body(true)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Boolean>builder()
                    .body(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @PostMapping("/complete/{id}")
    public ResponseEntity<?> completeOrder(@PathVariable Long id) {
        try {
            service.completeOrder(id);
            ApiResponse<Boolean> response = ApiResponse.<Boolean>builder()
                    .message("Hoàn thành đơn hàng thành công")
                    .body(true)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Boolean>builder()
                    .body(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @GetMapping("/pay")
    public ResponseEntity<?> findOrderToPayByTable(@RequestParam Long tableId) {
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .body(service.findByTableIdAndStatus(tableId, OrderStatus.valueOf("COOKED")))
                .message("Tìm đơn món của bàn để thanh toán")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/customer/table")
    public ResponseEntity<?> findByCustomerTable(@RequestParam("tableId") Long tableId) {
        ApiResponse<List<OrderDto>> apiResponse = ApiResponse.<List<OrderDto>>builder()
                .body(service.findByCustomerTable(tableId))
                .message("Lấy thông tin danh sách đơn món theo bàn khách hàng thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> confirm(@RequestParam("orderId") Long orderId) {
        try {
            service.confirm(orderId);
            ApiResponse<Boolean> response = ApiResponse.<Boolean>builder()
                    .message("Xác nhận đơn món thành công")
                    .body(true)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Boolean>builder()
                    .body(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @GetMapping("/customer/{customerPhone}")
    public ResponseEntity<?> findByTable(
            @PathVariable String customerPhone) {
        ApiResponse<List<OrderDto>> apiResponse = ApiResponse.<List<OrderDto>>builder()
                .body(service.findByCustomerPhone(customerPhone))
                .message("Lấy danh sách đơn món bởi khách hàng thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/table")
    public ResponseEntity<?> findByTableOrder(@RequestParam("tableId") Long tableId) {
        ApiResponse<List<OrderDto>> apiResponse = ApiResponse.<List<OrderDto>>builder()
                .body(service.findByTableOrder(tableId))
                .message("Lấy danh sách đơn món bởi bàn trong order thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    /** Gộp nhiều đơn cùng bàn thành 1 đơn. */
    @PostMapping("/merge")
    public ResponseEntity<?> merge(@RequestParam("tableId") Long tableId,
            @RequestParam("orderIds") List<Long> orderIds) {
        try {
            ApiResponse<OrderDto> apiResponse = ApiResponse.<OrderDto>builder()
                    .body(service.merge(tableId, orderIds))
                    .message("Gộp đơn hàng thành công")
                    .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<OrderDto>builder()
                    .body(null)
                    .message(e.getMessage())
                    .build());
        }
    }
}
