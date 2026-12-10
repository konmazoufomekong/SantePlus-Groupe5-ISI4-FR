package com.santeplus.notifications_service.controller;

import com.santeplus.notifications_service.erreur.ErreurMetier;
import com.santeplus.notifications_service.model.Appareil;
import com.santeplus.notifications_service.repository.AppareilRepository;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AppareilController {

    private final AppareilRepository repository;

    @PutMapping("/api/notifications/appareils/{patientId}")
    public Map<String, Object> enregistrer(@PathVariable Long patientId,
                                           @Valid @RequestBody AppareilDemande demande,
                                           @RequestHeader(name = "X-User-Role", required = false) String role,
                                           @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        if ("PATIENT".equals(role) && !String.valueOf(patientId).equals(patientHeader)) {
            throw new ErreurMetier(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé.");
        }
        repository.save(new Appareil(patientId, demande.fcmToken()));
        return Map.of("patientId", patientId, "enregistre", true);
    }
}