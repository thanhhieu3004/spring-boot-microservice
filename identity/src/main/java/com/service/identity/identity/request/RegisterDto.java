package com.service.identity.identity.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class RegisterDto {
    private String username;
    private String email;
    private String password;
    private String role;
    private String lastName;
    private String firstName;
}
