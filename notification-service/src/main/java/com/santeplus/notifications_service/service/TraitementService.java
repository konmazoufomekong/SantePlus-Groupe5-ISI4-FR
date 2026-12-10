package com.santeplus.notifications_service.service;

import com.santeplus.notifications_service.client.ClientPatients;
import com.santeplus.notifications_service.client.PatientDto;
import com.santeplus.notifications_service.model.Appareil;
import com.santeplus.notifications_service.model.EvenementTraite;
import com.santeplus.notifications_service.model.Envoi;
import com.santeplus.notifications_service.repository.AppareilRepository;
import com.santeplus.notifications_service.repository.EnvoiRepository;
import com.santeplus.notifications_service.repository.EvenementTraiteRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TraitementService {

    private final EvenementTraiteRepository evenements;
    private final AppareilRepository appareils;
    private final EnvoiRepository envois;
    private final ClientPatients clientPatients;
    private final FcmService fcmService;

    @Transactional
    @SuppressWarnings("unchecked")
    public void traiter(String message) {
        Map<String, Object> evenement = JsonParserFactory.getJsonParser().parseMap(message);
        UUID eventId = UUID.fromString((String) evenement.get("eventId"));
        String type = (String) evenement.get("type");
        Map<String, Object> data = (Map<String, Object>) evenement.get("data");
        Long patientId = ((Number) data.get("patientId")).longValue();
        String date = (String) data.get("date");
        String heure = (String) data.get("heure");

        if (evenements.existsById(eventId)) {
            log.info("Événement déjà traité, ignoré : {}", eventId);
            return;
        }
        evenements.save(new EvenementTraite(eventId, type, Instant.now()));

        PatientDto patient = clientPatients.patient(patientId);
        String action = "RendezVousConfirme".equals(type) ? "confirmé" : "annulé";
        String texte = "Votre rendez-vous du " + date + " à " + heure + " est " + action + ".";

        log.info("COURRIEL simulé à {} : {}", patient.courriel(), texte);
        envois.save(new Envoi(eventId, "EMAIL", "ENVOYE"));

        Optional<Appareil> appareil = appareils.findById(patientId);
        if (appareil.isEmpty()) {
            log.warn("Aucun appareil enregistré pour le patient {} : FCM ignoré", patientId);
            envois.save(new Envoi(eventId, "FCM", "IGNORE"));
            return;
        }
        fcmService.envoyer(appareil.get().getFcmToken());
        envois.save(new Envoi(eventId, "FCM", "ENVOYE"));
    }
}