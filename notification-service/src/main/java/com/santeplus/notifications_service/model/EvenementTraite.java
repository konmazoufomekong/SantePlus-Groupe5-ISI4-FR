package com.santeplus.notifications_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "evenement_traite")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvenementTraite {

    @Id
    private UUID eventId;

    private String type;

    private Instant traiteLe;
}