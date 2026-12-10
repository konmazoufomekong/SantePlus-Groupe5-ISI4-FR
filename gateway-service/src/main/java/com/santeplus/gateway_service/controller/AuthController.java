package com.santeplus.gateway_service.controller;

import com.santeplus.gateway_service.securite.JwtService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> demande) {
        String utilisateur = demande.get("username");
        String motDePasse = demande.get("password");
        String role;
        String patientId;

        if ("secretariat".equals(utilisateur) && "secretariat123".equals(motDePasse)) {
            role = "SECRETARIAT";
            patientId = "0";
        } else if ("awa".equals(utilisateur) && "awa123".equals(motDePasse)) {
            role = "PATIENT";
            patientId = "1";
        } else if ("jean".equals(utilisateur) && "jean123".equals(motDePasse)) {
            role = "PATIENT";
            patientId = "2";
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", "IDENTIFIANTS_INVALIDES", "message", "Identifiants invalides."));
        }

        String token = jwtService.creer(utilisateur, role, patientId);
        return ResponseEntity.ok(Map.of("token", token, "role", role, "patientId", patientId));
    }
}