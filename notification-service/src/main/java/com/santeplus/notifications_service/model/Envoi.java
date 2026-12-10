package com.santeplus.notifications_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "envoi")
@Getter
@Setter
@NoArgsConstructor
public class Envoi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID eventId;

    private String canal;

    private String statut;

    private Instant dateEnvoi;

    public Envoi(UUID eventId, String canal, String statut) {
        this.eventId = eventId;
        this.canal = canal;
        this.statut = statut;
        this.dateEnvoi = Instant.now();
    }
}