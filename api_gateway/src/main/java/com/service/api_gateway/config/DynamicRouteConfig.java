package com.service.api_gateway.config;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import reactor.core.publisher.Flux;

/**
 * Sinh route động từ các service đang đăng ký trên Eureka.
 *
 * <p>
 * Giữ nguyên prefix public API (ví dụ /order/** -> lb://order) như cấu hình cũ,
 * nhưng route chỉ được tạo khi service tương ứng còn sống. Gateway tự refresh
 * route definitions khi nhận HeartbeatEvent từ Eureka.
 * </p>
 */
@Configuration
public class DynamicRouteConfig {
    private static final Logger log = LoggerFactory.getLogger(DynamicRouteConfig.class);

    /** prefix public -> spring.application.name của service. */
    private static final Map<String, String> PREFIX_TO_SERVICE = Map.ofEntries(
            Map.entry("identity", "identity-service"),
            Map.entry("restaurant", "restaurant"),
            Map.entry("reservation", "reservation"),
            Map.entry("payment", "payment"),
            Map.entry("menu", "menu"),
            Map.entry("kitchen", "kitchen"),
            Map.entry("customer", "customer"),
            Map.entry("notification", "notification"),
            Map.entry("order", "order"));

    @Bean
    public RouteDefinitionLocator eurekaRouteDefinitionLocator(DiscoveryClient discoveryClient) {
        return () -> Flux.defer(() -> {
            Set<String> discovered;
            try {
                discovered = new HashSet<>(discoveryClient.getServices());
            } catch (Exception e) {
                // Eureka chưa sẵn sàng: vẫn tạo route để request báo 503 thay vì 404.
                log.warn("Không lấy được danh sách service từ Eureka: {}", e.getMessage());
                discovered = Set.of();
            }

            final Set<String> available = Set.copyOf(discovered);
            final boolean filterByDiscovery = !available.isEmpty();
            return Flux.fromIterable(PREFIX_TO_SERVICE.entrySet())
                    .filter(entry -> !filterByDiscovery || available.contains(entry.getValue()))
                    .map(entry -> buildRoute(entry.getKey(), entry.getValue()));
        });
    }

    private RouteDefinition buildRoute(String prefix, String serviceId) {
        RouteDefinition route = new RouteDefinition();
        route.setId(prefix + "_route");
        route.setUri(URI.create("lb://" + serviceId));
        route.setPredicates(List.of(new PredicateDefinition("Path=/" + prefix + "/**")));
        route.setFilters(List.of(
                new FilterDefinition("StripPrefix=1"),
                new FilterDefinition("TokenRelay"),
                new FilterDefinition("SecurityHeaderFilter"),
                new FilterDefinition("CircuitBreaker=defaultCircuitBreaker")));
        return route;
    }
}