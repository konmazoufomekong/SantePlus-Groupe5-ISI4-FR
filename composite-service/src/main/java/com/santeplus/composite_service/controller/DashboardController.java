package com.santeplus.composite_service.controller;

import com.santeplus.composite_service.dto.Dto.RendezVousEnrichi;
import com.santeplus.composite_service.dto.Dto.TableauDeBord;
import com.santeplus.composite_service.erreur.ErreurMetier;
import com.santeplus.composite_service.service.DashboardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard/patients/{patientId}")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    public TableauDeBord tableau(@PathVariable Long patientId,
                                 @RequestHeader(name = "X-User-Role", required = false) String role,
                                 @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        verifier(role, patientHeader, patientId);
        return service.tableauDeBord(patientId);
    }

    @GetMapping("/historique")
    public List<RendezVousEnrichi> historique(@PathVariable Long patientId,
                                              @RequestParam(required = false) String du,
                                              @RequestParam(required = false) String au,
                                              @RequestParam(required = false) String statut,
                                              @RequestHeader(name = "X-User-Role", required = false) String role,
                                              @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        verifier(role, patientHeader, patientId);
        return service.historique(patientId, du, au, statut);
    }

    private void verifier(String role, String patientHeader, Long patientId) {
        if ("PATIENT".equals(role) && !String.valueOf(patientId).equals(patientHeader)) {
            throw new ErreurMetier(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé.");
        }
    }
}