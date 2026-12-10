package com.santeplus.rendezvous_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "rendez_vous")
@Getter
@Setter
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;

    private Long creneauId;

    private Long praticienId;

    @Column(name = "date_creneau")
    private LocalDate date;

    @Column(name = "heure_creneau")
    private LocalTime heure;

    private String statut;

    private Instant creeLe;

    private Instant annuleLe;
}