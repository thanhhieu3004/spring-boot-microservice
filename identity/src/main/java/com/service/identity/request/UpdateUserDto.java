package com.service.identity.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @Builder @NoArgsConstructor
public class UpdateUserDto {
    private String email;
    private String firstName;
    private String lastName;
    private Boolean enabled; 
}
