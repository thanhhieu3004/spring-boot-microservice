package com.service.api_gateway.config;

import java.util.stream.Collectors;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class SecurityHeaderFilter
        extends AbstractGatewayFilterFactory<SecurityHeaderFilter.Config> {

    public SecurityHeaderFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> exchange.getPrincipal()
                // AnonymousAuthenticationToken không phải JwtAuthenticationToken -> ofType để
                // tránh ClassCastException.
                .ofType(JwtAuthenticationToken.class)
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
                .switchIfEmpty(Mono.defer(() -> {
                    // Không có JWT: chỉ cho phép các route công khai, còn lại trả 401
                    // thay vì lặng lẽ chuyển tiếp request chưa xác thực.
                    if (isPublicRoute(exchange.getRequest())) {
                        return chain.filter(exchange);
                    }
                    return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "Yêu cầu cần xác thực"));
                }));
    }

    private boolean isPublicRoute(ServerHttpRequest request) {
        String path = request.getPath().value();
        HttpMethod method = request.getMethod();
        if (method == null) {
            return false;
        }
        return (method == HttpMethod.GET && path.startsWith("/menu/api/"))
                || (method == HttpMethod.POST && path.startsWith("/order/api/"))
                || (method == HttpMethod.GET && path.startsWith("/restaurant/api/table/qrCode/"))
                || path.startsWith("/payment/api/payment/");
    }

    public static class Config {
    }
}