package com.service.api_gateway.config;

import java.util.stream.Collectors;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Component
public class SecurityHeaderFilter
        extends AbstractGatewayFilterFactory<SecurityHeaderFilter.Config> {

    public SecurityHeaderFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> exchange.getPrincipal()
                .cast(JwtAuthenticationToken.class)
                .flatMap(jwtAuth -> {

                    Jwt jwt = jwtAuth.getToken();

                    String userId = jwt.getSubject();

                    String roles = jwtAuth.getAuthorities()
                            .stream()
                            .map(authority -> authority.getAuthority())
                            .collect(Collectors.joining(","));

                    ServerHttpRequest request = exchange.getRequest()
                            .mutate()
                            .headers(headers -> {
                                // Không cho client tự giả mạo
                                headers.remove("X-User-Id");
                                headers.remove("X-User-Roles");
                            })
                            .header("X-User-Id", userId)
                            .header("X-User-Roles", roles)
                            .build();

                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(request)
                            .build();

                    return chain.filter(mutatedExchange);
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    public static class Config {
    }
}

