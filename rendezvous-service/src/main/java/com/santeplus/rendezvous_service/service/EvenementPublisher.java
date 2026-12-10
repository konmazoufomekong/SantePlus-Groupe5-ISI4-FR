package com.santeplus.rendezvous_service.service;

import com.santeplus.rendezvous_service.model.RendezVous;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EvenementPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publier(String type, String cleRoutage, RendezVous rdv) {
        String json = "{\"eventId\":\"" + UUID.randomUUID() + "\","
                + "\"type\":\"" + type + "\","
                + "\"occurredAt\":\"" + Instant.now() + "\","
                + "\"data\":{\"rendezVousId\":" + rdv.getId()
                + ",\"patientId\":" + rdv.getPatientId()
                + ",\"creneauId\":" + rdv.getCreneauId()
                + ",\"praticienId\":" + rdv.getPraticienId()
                + ",\"date\":\"" + rdv.getDate() + "\""
                + ",\"heure\":\"" + rdv.getHeure() + "\"}}";
        try {
            rabbitTemplate.convertAndSend("rdv.events", cleRoutage, json);
        } catch (AmqpException e) {
            log.error("Événement non publié, RabbitMQ indisponible : {}", e.getMessage());
        }
    }
}