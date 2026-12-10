package com.santeplus.rendezvous_service.service;

import com.santeplus.rendezvous_service.client.ClientServices;
import com.santeplus.rendezvous_service.client.CreneauDto;
import com.santeplus.rendezvous_service.client.PatientDto;
import com.santeplus.rendezvous_service.erreur.ErreurMetier;
import com.santeplus.rendezvous_service.model.RendezVous;
import com.santeplus.rendezvous_service.repository.RendezVousRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RendezVousService {

    private final RendezVousRepository repository;
    private final ClientServices clients;
    private final EvenementPublisher publisher;

    public RendezVous reserver(Long patientId, Long creneauId) {
        PatientDto patient = clients.patient(patientId);
        if (!"ACTIF".equals(patient.statut())) {
            throw new ErreurMetier(HttpStatus.UNPROCESSABLE_ENTITY, "PATIENT_INACTIF", "Le patient est inactif.");
        }
        CreneauDto creneau = clients.creneau(creneauId);

        RendezVous rdv = new RendezVous();
        rdv.setPatientId(patientId);
        rdv.setCreneauId(creneauId);
        rdv.setPraticienId(creneau.praticienId());
        rdv.setDate(LocalDate.parse(creneau.date()));
        rdv.setHeure(LocalTime.parse(creneau.heure()));
        rdv.setStatut("CONFIRME");
        rdv.setCreeLe(Instant.now());

        try {
            rdv = repository.saveAndFlush(rdv);
        } catch (DataIntegrityViolationException e) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "CRENEAU_DEJA_RESERVE", "Ce créneau est déjà réservé.");
        }

        publisher.publier("RendezVousConfirme", "rdv.confirme", rdv);
        return rdv;
    }

    public RendezVous trouver(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ErreurMetier(HttpStatus.NOT_FOUND, "RDV_INTROUVABLE", "Rendez-vous introuvable."));
    }

    public RendezVous annuler(RendezVous rdv) {
        if ("ANNULE".equals(rdv.getStatut())) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "RDV_DEJA_ANNULE", "Ce rendez-vous est déjà annulé.");
        }
        rdv.setStatut("ANNULE");
        rdv.setAnnuleLe(Instant.now());
        RendezVous enregistre = repository.saveAndFlush(rdv);
        publisher.publier("RendezVousAnnule", "rdv.annule", enregistre);
        return enregistre;
    }

    public List<RendezVous> lister(Long patientId, String statut, String du, String au) {
        LocalDate debut = lireDate(du);
        LocalDate fin = lireDate(au);
        if (debut != null && fin != null && debut.isAfter(fin)) {
            throw periodeInvalide();
        }
        List<RendezVous> liste = patientId == null ? repository.findAll() : repository.findByPatientId(patientId);
        return liste.stream()
                .filter(r -> statut == null || r.getStatut().equals(statut))
                .filter(r -> debut == null || !r.getDate().isBefore(debut))
                .filter(r -> fin == null || !r.getDate().isAfter(fin))
                .sorted(Comparator.comparing(RendezVous::getDate).thenComparing(RendezVous::getHeure))
                .toList();
    }

    public List<Long> creneauxReserves(List<Long> creneauIds) {
        return repository.findByCreneauIdInAndStatut(creneauIds, "CONFIRME").stream()
                .map(RendezVous::getCreneauId)
                .toList();
    }

    private LocalDate lireDate(String texte) {
        if (texte == null) {
            return null;
        }
        try {
            return LocalDate.parse(texte);
        } catch (DateTimeParseException e) {
            throw periodeInvalide();
        }
    }

    private ErreurMetier periodeInvalide() {
        return new ErreurMetier(HttpStatus.BAD_REQUEST, "PERIODE_INVALIDE", "La période est invalide.");
    }
}