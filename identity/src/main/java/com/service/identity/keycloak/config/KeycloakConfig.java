package com.service.identity.keycloak.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class KeycloakConfig {
    @Value("${keycloak.auth-server-url}") private String authUrl;
    @Value("${keycloak.realm}") private String realm;
    @Value("${keycloak.admin.username}") private String username;
    @Value("${keycloak.admin.password}") private String password;

    @Bean
    public Keycloak keycloakAdminClient() {
        return KeycloakBuilder.builder()
                .serverUrl(authUrl)
                .realm("master") // Thường dùng realm master để quản trị
                .username(username)
                .password(password)
                .clientId("admin-cli")
                .grantType(OAuth2Constants.PASSWORD)
                .build();
    }
}
