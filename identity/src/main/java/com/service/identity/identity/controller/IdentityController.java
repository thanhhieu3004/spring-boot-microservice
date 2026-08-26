package com.service.identity.identity.controller;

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

import com.service.identity.identity.request.RegisterDto;
import com.service.identity.identity.respose.ApiResponse;
import com.service.identity.identity.service.IdentityService;
import com.service.identity.request.UpdateUserDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/identity")
@RequiredArgsConstructor
public class IdentityController {

    private final IdentityService service;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDto dto) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                .body(service.register(dto))
                .message("Đăng ký thành công")
                .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                .body(null)
                .message(e.getMessage())
                .build();
            return ResponseEntity.ok(apiResponse);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.login(username, password))
                    .message("Đăng nhập thành công")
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

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestParam String refreshToken) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                                .body(service.refreshToken(refreshToken))
                                .message("Refresh token thành công")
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

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestParam String refreshToken) {
        try {
            service.logout(refreshToken);
            ApiResponse<?> apiResponse = ApiResponse.builder()
                                                .body(null)
                                                .message("Đăng xuất thành công")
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

    // 5. LẤY MỘT USER THEO ID
    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable String userId) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.getUserById(userId))
                    .message("Lấy thông tin user thành công")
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

    // 5b. LẤY USER THEO USERNAME
    @GetMapping("/users/search")
    public ResponseEntity<?> getUserByUsername(@RequestParam String username) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.getUserByUsername(username))
                    .message("Lấy thông tin user thành công")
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

    // 6. LẤY TẤT CẢ USER
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.getAllUsers())
                    .message("Lấy danh sách user thành công")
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

    // 7. CẬP NHẬT THÔNG TIN USER
    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable String userId, @RequestBody UpdateUserDto dto) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.updateUser(userId, dto))
                    .message("Cập nhật user thành công")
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

    // 8. CẬP NHẬT MẬT KHẨU
    @PutMapping("/users/{userId}/password")
    public ResponseEntity<?> updatePassword(@PathVariable String userId, @RequestParam String newPassword) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.updatePassword(userId, newPassword))
                    .message("Cập nhật mật khẩu thành công")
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

    // 9. CẬP NHẬT ROLES (thay thế toàn bộ role)
    @PutMapping("/users/{userId}/roles")
    public ResponseEntity<?> updateUserRoles(@PathVariable String userId, @RequestBody List<String> roles) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.updateUserRoles(userId, roles))
                    .message("Cập nhật roles thành công")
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

    // 9b. THÊM ROLE (không xóa role cũ)
    @PostMapping("/users/{userId}/roles")
    public ResponseEntity<?> addRolesToUser(@PathVariable String userId, @RequestBody List<String> roles) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.addRolesToUser(userId, roles))
                    .message("Thêm roles thành công")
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

    // 9c. LẤY DANH SÁCH ROLE CỦA USER
    @GetMapping("/users/{userId}/roles")
    public ResponseEntity<?> getUserRoles(@PathVariable String userId) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.getUserRoles(userId))
                    .message("Lấy roles thành công")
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

    // 10. XÓA USER
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable String userId) {
        try {
            ApiResponse<?> apiResponse = ApiResponse.builder()
                    .body(service.deleteUser(userId))
                    .message("Xóa user thành công")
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
