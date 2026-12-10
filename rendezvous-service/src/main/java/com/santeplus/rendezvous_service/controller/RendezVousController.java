package com.santeplus.rendezvous_service.controller;

import com.santeplus.rendezvous_service.erreur.ErreurMetier;
import com.santeplus.rendezvous_service.model.RendezVous;
import com.santeplus.rendezvous_service.service.RendezVousService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rendezvous")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVous reserver(@Valid @RequestBody ReservationDemande demande,
                               @RequestHeader(name = "X-User-Role", required = false) String role,
                               @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        verifier(role, patientHeader, demande.patientId());
        return service.reserver(demande.patientId(), demande.creneauId());
    }

    @PostMapping("/{id}/annulation")
    public RendezVous annuler(@PathVariable Long id,
                              @RequestHeader(name = "X-User-Role", required = false) String role,
                              @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        RendezVous rdv = service.trouver(id);
        verifier(role, patientHeader, rdv.getPatientId());
        return service.annuler(rdv);
    }

    @GetMapping("/reserves")
    public Map<String, List<Long>> reserves(@RequestParam List<Long> creneauIds) {
        return Map.of("creneauIdsReserves", service.creneauxReserves(creneauIds));
    }

    @GetMapping("/{id}")
    public RendezVous trouver(@PathVariable Long id,
                              @RequestHeader(name = "X-User-Role", required = false) String role,
                              @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        RendezVous rdv = service.trouver(id);
        verifier(role, patientHeader, rdv.getPatientId());
        return rdv;
    }

    @GetMapping
    public List<RendezVous> lister(@RequestParam(required = false) Long patientId,
                                   @RequestParam(required = false) String statut,
                                   @RequestParam(required = false) String du,
                                   @RequestParam(required = false) String au,
                                   @RequestHeader(name = "X-User-Role", required = false) String role,
                                   @RequestHeader(name = "X-Patient-Id", required = false) String patientHeader) {
        Long patientCherche = patientId;
        if ("PATIENT".equals(role)) {
            if (patientCherche == null) {
                patientCherche = Long.valueOf(patientHeader);
            } else {
                verifier(role, patientHeader, patientCherche);
            }
        }
        return service.lister(patientCherche, statut, du, au);
    }

    private void verifier(String role, String patientHeader, Long patientId) {
        if ("PATIENT".equals(role) && !String.valueOf(patientId).equals(patientHeader)) {
            throw new ErreurMetier(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé.");
        }
    }
}