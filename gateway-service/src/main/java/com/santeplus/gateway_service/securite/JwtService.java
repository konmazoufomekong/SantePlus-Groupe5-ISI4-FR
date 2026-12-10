package com.santeplus.gateway_service.securite;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey cle;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String creer(String utilisateur, String role, String patientId) {
        return Jwts.builder()
                .subject(utilisateur)
                .claim("role", role)
                .claim("patientId", patientId)
                .expiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(cle, Jwts.SIG.HS256)
                .compact();
    }

    public Claims lire(String token) {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload();
    }
}