package com.service.identity.identity.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.service.identity.identity.request.RegisterDto;
import com.service.identity.request.UpdateUserDto;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IdentityService {
    private final Keycloak keycloak;

    @Value("${keycloak.auth-server-url}")
    private String authUrl;
    @Value("${keycloak.realm}")
    private String realm;
    @Value("${keycloak.client-id}")
    private String clientId;
    @Value("${keycloak.client-secret}")
    private String clientSecret;

    // 1. REGISTER (Đăng ký User và gán Role)
    public String register(RegisterDto dto) {
        UserRepresentation user = new UserRepresentation();
        user.setLastName(dto.getLastName());
        user.setFirstName(dto.getFirstName());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setEnabled(true);

        // Đặt mật khẩu
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(dto.getPassword());
        credential.setTemporary(false);
        user.setCredentials(Collections.singletonList(credential));

        UsersResource usersResource = keycloak.realm(realm).users();
        Response response = usersResource.create(user);

        if (response.getStatus() == 201) {
            // Lấy User ID vừa tạo để gán Role
            String userId = CreatedResponseUtil.getCreatedId(response);
            assignRoleToUser(userId, dto.getRole()); // Ví dụ: "CUSTOMER"
            return "User registered successfully";
        }
        throw new RuntimeException("Registration failed: " + response.getStatusInfo());
    }

    private void assignRoleToUser(String userId, String roleName) {
        RoleRepresentation role = keycloak.realm(realm).roles().get(roleName).toRepresentation();
        keycloak.realm(realm).users().get(userId).roles().realmLevel().add(Collections.singletonList(role));
    }

    // 2. LOGIN (Lấy Access Token & Refresh Token)
    public Map<String, Object> login(String username, String password) {
        try {
            String tokenUrl = authUrl + "/realms/" + realm + "/protocol/openid-connect/token";

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("grant_type", "password");
            map.add("client_id", clientId);
            map.add("client_secret", clientSecret);
            map.add("username", username);
            map.add("password", password);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            return restTemplate.postForObject(tokenUrl, request, Map.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new RuntimeException("Sài tài khoản/mật khẩu");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // 3. REFRESH TOKEN
    public Map<String, Object> refreshToken(String refreshToken) {
        try {
            String tokenUrl = authUrl + "/realms/" + realm + "/protocol/openid-connect/token";

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("grant_type", "refresh_token");
            map.add("client_id", clientId);
            map.add("client_secret", clientSecret);
            map.add("refresh_token", refreshToken);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            return restTemplate.postForObject(tokenUrl, request, Map.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new RuntimeException("Không có quyền refreshtoken");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // 4. LOGOUT
    public void logout(String refreshToken) {
        try {
            String logoutUrl = authUrl + "/realms/" + realm + "/protocol/openid-connect/logout";

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("client_id", clientId);
            map.add("client_secret", clientSecret);
            map.add("refresh_token", refreshToken);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            restTemplate.postForEntity(logoutUrl, request, String.class);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // 5. LẤY MỘT USER THEO ID
    public UserRepresentation getUserById(String userId) {
        try {
            return keycloak.realm(realm).users().get(userId).toRepresentation();
        } catch (NotFoundException e) {
            throw new RuntimeException("User not found: " + userId);
        }
    }

    // 5b. LẤY USER THEO USERNAME (tiện dùng khi không có sẵn userId)
    public UserRepresentation getUserByUsername(String username) {
        List<UserRepresentation> users = keycloak.realm(realm).users().search(username, true);
        if (users.isEmpty()) {
            throw new RuntimeException("User not found: " + username);
        }
        return users.get(0);
    }

    public List<UserRepresentation> getAllUsers() {
        return keycloak.realm(realm).users().list();
    }

    // 7. CẬP NHẬT THÔNG TIN USER (email, tên, ...)
    public String updateUser(String userId, UpdateUserDto dto) {
        UserResource userResource = keycloak.realm(realm).users().get(userId);
        UserRepresentation user = userResource.toRepresentation();

        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName());
        }
        if (dto.getEnabled() != null) {
            user.setEnabled(dto.getEnabled());
        }

        userResource.update(user);
        return "User updated successfully";
    }

    // 8. CẬP NHẬT MẬT KHẨU (RESET PASSWORD)
    public String updatePassword(String userId, String newPassword) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(newPassword);
        credential.setTemporary(false); // true nếu muốn bắt user đổi mật khẩu ở lần login kế tiếp

        keycloak.realm(realm).users().get(userId).resetPassword(credential);
        return "Password updated successfully";
    }

    // 9. CẬP NHẬT ROLES (gỡ role cũ, gán role mới)
    public String updateUserRoles(String userId, List<String> newRoleNames) {
        UserResource userResource = keycloak.realm(realm).users().get(userId);
        RoleMappingResource roleMappingResource = userResource.roles();

        // Gỡ toàn bộ realm role hiện tại (trừ role mặc định như "default-roles-xxx" nếu
        // cần giữ lại)
        List<RoleRepresentation> currentRoles = roleMappingResource.realmLevel().listAll();
        if (!currentRoles.isEmpty()) {
            roleMappingResource.realmLevel().remove(currentRoles);
        }

        // Gán role mới
        List<RoleRepresentation> rolesToAdd = newRoleNames.stream()
                .map(roleName -> keycloak.realm(realm).roles().get(roleName).toRepresentation())
                .collect(Collectors.toList());
        roleMappingResource.realmLevel().add(rolesToAdd);

        return "User roles updated successfully";
    }

    // 9b. CHỈ THÊM ROLE (không xóa role cũ)
    public String addRolesToUser(String userId, List<String> roleNames) {
        List<RoleRepresentation> rolesToAdd = roleNames.stream()
                .map(roleName -> keycloak.realm(realm).roles().get(roleName).toRepresentation())
                .collect(Collectors.toList());
        keycloak.realm(realm).users().get(userId).roles().realmLevel().add(rolesToAdd);
        return "Roles added successfully";
    }

    // 9c. LẤY DANH SÁCH ROLE CỦA USER
    public List<RoleRepresentation> getUserRoles(String userId) {
        return keycloak.realm(realm).users().get(userId).roles().realmLevel().listAll();
    }

    // 10. XÓA USER
    public String deleteUser(String userId) {
        Response response = keycloak.realm(realm).users().delete(userId);
        if (response.getStatus() == 204) {
            return "User deleted successfully";
        }
        throw new RuntimeException("Delete failed: " + response.getStatusInfo());
    }

}
