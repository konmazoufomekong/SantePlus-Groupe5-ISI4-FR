package com.santeplus.gateway_service.securite;

import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtFiltre implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String chemin = exchange.getRequest().getPath().value();
        if (chemin.startsWith("/auth")) {
            return chain.filter(exchange);
        }

        String autorisation = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorisation == null || !autorisation.startsWith("Bearer ")) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "NON_AUTHENTIFIE", "Jeton absent ou invalide.");
        }

        Claims claims;
        try {
            claims = jwtService.lire(autorisation.substring(7));
        } catch (Exception e) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "NON_AUTHENTIFIE", "Jeton absent ou invalide.");
        }

        String role = claims.get("role", String.class);
        String patientId = claims.get("patientId", String.class);
        HttpMethod methode = exchange.getRequest().getMethod();

        if (!accesAutorise(role, patientId, methode, chemin)) {
            return refuser(exchange, HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé.");
        }

        ServerHttpRequest requete = exchange.getRequest().mutate().headers(entetes -> {
            entetes.remove("X-User-Role");
            entetes.remove("X-Patient-Id");
            entetes.add("X-User-Role", role);
            if ("PATIENT".equals(role)) {
                entetes.add("X-Patient-Id", patientId);
            }
        }).build();

        return chain.filter(exchange.mutate().request(requete).build());
    }

    private boolean accesAutorise(String role, String patientId, HttpMethod methode, String chemin) {
        if ("SECRETARIAT".equals(role)) {
            return true;
        }
        if (!"PATIENT".equals(role)) {
            return false;
        }
        boolean lecture = HttpMethod.GET.equals(methode);
        if (commencePar(chemin, "/api/praticiens") || commencePar(chemin, "/api/creneaux")) {
            return lecture;
        }
        if (commencePar(chemin, "/api/rendezvous")) {
            return true;
        }
        if (chemin.equals("/api/patients/" + patientId)) {
            return lecture;
        }
        if (commencePar(chemin, "/api/dashboard/patients/" + patientId)) {
            return lecture;
        }
        return chemin.equals("/api/notifications/appareils/" + patientId);
    }

    private boolean commencePar(String chemin, String base) {
        return chemin.equals(base) || chemin.startsWith(base + "/");
    }

    private Mono<Void> refuser(ServerWebExchange exchange, HttpStatus statut, String code, String message) {
        byte[] corps = ("{\"code\":\"" + code + "\",\"message\":\"" + message + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponse().setStatusCode(statut);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(corps)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}