package com.santeplus.composite_service.service;

import com.santeplus.composite_service.client.ClientServices;
import com.santeplus.composite_service.dto.Dto.PatientDto;
import com.santeplus.composite_service.dto.Dto.PraticienDto;
import com.santeplus.composite_service.dto.Dto.RendezVousDto;
import com.santeplus.composite_service.dto.Dto.RendezVousEnrichi;
import com.santeplus.composite_service.dto.Dto.TableauDeBord;
import com.santeplus.composite_service.erreur.ErreurMetier;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClientServices clients;

    public TableauDeBord tableauDeBord(Long patientId) {
        PatientDto patient = clients.patient(patientId);
        List<RendezVousDto> rendezVous = clients.rendezVous(patientId, "CONFIRME", LocalDate.now().toString(), null);
        return new TableauDeBord(patient, enrichir(rendezVous));
    }

    public List<RendezVousEnrichi> historique(Long patientId, String du, String au, String statut) {
        verifierPeriode(du, au);
        clients.patient(patientId);
        return enrichir(clients.rendezVous(patientId, statut, du, au));
    }

    private List<RendezVousEnrichi> enrichir(List<RendezVousDto> rendezVous) {
        Map<Long, PraticienDto> praticiens = new HashMap<>();
        List<RendezVousEnrichi> resultat = new ArrayList<>();
        for (RendezVousDto r : rendezVous) {
            PraticienDto praticien = praticiens.computeIfAbsent(r.praticienId(), clients::praticien);
            resultat.add(new RendezVousEnrichi(r.id(), r.date(), r.heure(), r.statut(), praticien));
        }
        return resultat;
    }

    private void verifierPeriode(String du, String au) {
        try {
            LocalDate debut = du == null ? null : LocalDate.parse(du);
            LocalDate fin = au == null ? null : LocalDate.parse(au);
            if (debut != null && fin != null && debut.isAfter(fin)) {
                throw periodeInvalide();
            }
        } catch (DateTimeParseException e) {
            throw periodeInvalide();
        }
    }

    private ErreurMetier periodeInvalide() {
        return new ErreurMetier(HttpStatus.BAD_REQUEST, "PERIODE_INVALIDE", "La période est invalide.");
    }
}