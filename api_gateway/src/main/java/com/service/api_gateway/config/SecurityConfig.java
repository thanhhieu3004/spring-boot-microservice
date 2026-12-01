package com.service.api_gateway.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity // Lưu ý: Dùng WebFlux cho Gateway
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/identity/api/identity/login").permitAll()
                .pathMatchers("/identity/api/identity/refresh").permitAll()
                .pathMatchers("/identity/api/identity/logout").permitAll()
                .pathMatchers("/identity/api/**").hasAnyRole("ADMIN")
                
                .pathMatchers("/kitchen/api/**").hasAnyRole("ADMIN", "KITCHEN")

                .pathMatchers("/order/api/order/table").permitAll()
                .pathMatchers(HttpMethod.POST, "/order/api/order").permitAll()
                .pathMatchers("/order/api/**").hasAnyRole("WAITER", "ADMIN")
                
                .pathMatchers(HttpMethod.GET, "/menu/api/**").permitAll()
                .pathMatchers("/menu/api/**").hasAnyRole("ADMIN", "KITCHEN")

                .pathMatchers("/reservation/api/**").hasAnyRole("WAITER", "ADMIN")

                .pathMatchers("/restaurant/api/table/qrCode/**").permitAll()
                .pathMatchers("/restaurant/api/table/**").hasAnyRole("WAITER", "ADMIN")
                .pathMatchers(HttpMethod.GET, "/restaurant/api/restaurant/**").hasAnyRole("WAITER", "ADMIN")
                .pathMatchers(HttpMethod.GET, "/restaurant/api/floor/**").hasAnyRole("WAITER", "ADMIN")
                .pathMatchers("/restaurant/api/**").hasAnyRole("ADMIN")
                
                .pathMatchers("/payment/api/transaction/**").hasAnyRole("WAITER", "ADMIN")
                .pathMatchers("/payment/api/invoice/**").hasAnyRole("WAITER", "ADMIN")
                // Webhook IPN/Return của VNPAY/MoMo phải gọi được không cần đăng nhập.
                .pathMatchers("/payment/api/payment/**").permitAll()
                
                .pathMatchers("/customer/api/**").hasAnyRole("ADMIN", "WAITER")
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor()))
            );
        return http.build();
    }

    // Converter để bóc tách Role từ Keycloak JWT trong môi trường Reactive
    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        
        return jwt -> {
            Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(jwt);
            
            // Lấy roles từ realm_access trong Keycloak token
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                List<String> roles = (List<String>) realmAccess.get("roles");
                authorities.addAll(roles.stream()
                        .map(roleName -> new SimpleGrantedAuthority("ROLE_" + roleName))
                        .collect(Collectors.toList()));
            }
            System.out.println("JWT realm_access = " + realmAccess);
            System.out.println("AUTHORITIES = " + authorities);

            return Mono.just(new JwtAuthenticationToken(jwt, authorities));
        };
    }
}

