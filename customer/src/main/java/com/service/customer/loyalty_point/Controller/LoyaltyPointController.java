// package com.service.customer.loyalty_point.Controller;

// import java.util.List;

// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;
// import com.service.customer.loyalty_point.service.LoyaltyPointService;
// import com.service.customer.response.ApiResponse;

// import lombok.RequiredArgsConstructor;

// @RestController
// @RequestMapping("/api/loyalty_point")
// @RequiredArgsConstructor
// public class LoyaltyPointController {
//     private final LoyaltyPointService loyaltyPointService;

//     @PostMapping("/{id}")
//     public ResponseEntity<ApiResponse<List<LoyaltyPointEntity>>> findByCustomerId(@PathVariable Long id){
//         try {
//             return ResponseEntity.ok(ApiResponse.<List<LoyaltyPointEntity>>builder()
//                                             .body(loyaltyPointService.findByCustomerId(id))
//                                             .message("Lấy dữ liệu tích điểm thành công")
//                                             .build()    
//             );
//         } catch (Exception e) {
//             return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                                 .body(ApiResponse.<List<LoyaltyPointEntity>>builder()
//                                                                 .message(e.getMessage())
//                                                                 .body(null)
//                                                                 .build()
//                                 );
//         }
//     }

// }
