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
    @Value("${keycloak.admin.username:admin}") private String username;
    @Value("${keycloak.admin.password:admin}") private String password;
    @Value("${keycloak.admin.client-id:identity-service-admin}") private String adminClientId;
    @Value("${keycloak.admin.client-secret:}") private String adminClientSecret;

    /**
     * Admin client ưu tiên grantType client_credentials (service account
     * {@code identity-service-admin}). Nếu chưa cấu hình client secret thì fallback
     * về grantType password (admin-cli) để tương thích môi trường dev cũ.
     */
    @Bean
    public Keycloak keycloakAdminClient() {
        KeycloakBuilder builder = KeycloakBuilder.builder()
                .serverUrl(authUrl)
                .realm("master");

        if (adminClientSecret != null && !adminClientSecret.isBlank()) {
            return builder
                    .clientId(adminClientId)
                    .clientSecret(adminClientSecret)
                    .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                    .build();
        }

        return builder
                .username(username)
                .password(password)
                .clientId("admin-cli")
                .grantType(OAuth2Constants.PASSWORD)
                .build();
    }
}
