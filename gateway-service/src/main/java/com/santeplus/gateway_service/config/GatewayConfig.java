package com.santeplus.gateway_service.config;

import java.net.InetSocketAddress;
import java.util.List;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter limiteDebit() {
        return new RedisRateLimiter(5, 10);
    }

    @Bean
    public KeyResolver clePatient() {
        return exchange -> {
            String patientId = exchange.getRequest().getHeaders().getFirst("X-Patient-Id");
            if (patientId != null) {
                return Mono.just(patientId);
            }
            InetSocketAddress adresse = exchange.getRequest().getRemoteAddress();
            return Mono.just(adresse != null ? adresse.getAddress().getHostAddress() : "inconnu");
        };
    }

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder, RedisRateLimiter limiteDebit, KeyResolver clePatient) {
        return builder.routes()
                .route("reservation", r -> r.method(HttpMethod.POST).and().path("/api/rendezvous")
                        .filters(f -> f.requestRateLimiter(config -> {
                            config.setRateLimiter(limiteDebit);
                            config.setKeyResolver(clePatient);
                        }))
                        .uri("lb://rendezvous-service"))
                .route("rendezvous", r -> r.path("/api/rendezvous/**")
                        .uri("lb://rendezvous-service"))
                .route("patients", r -> r.path("/api/patients/**")
                        .uri("lb://patients-service"))
                .route("praticiens", r -> r.path("/api/praticiens/**", "/api/creneaux/**")
                        .uri("lb://praticiens-service"))
                .route("dashboard", r -> r.path("/api/dashboard/**")
                        .uri("lb://composite-service"))
                .route("notifications", r -> r.path("/api/notifications/**")
                        .uri("lb://notifications-service"))
                .build();
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return new CorsWebFilter(source);
    }
}