package com.santeplus.composite_service.dto;

import java.util.List;

public class Dto {

    public record PatientDto(Long id, String nom, String prenom, String dateNaissance,
                             String telephone, String courriel, String statut) {
    }

    public record PraticienDto(Long id, String nom, String prenom, String specialite, String site) {
    }

    public record RendezVousDto(Long id, Long patientId, Long creneauId, Long praticienId,
                                String date, String heure, String statut, String creeLe, String annuleLe) {
    }

    public record RendezVousEnrichi(Long id, String date, String heure, String statut, PraticienDto praticien) {
    }

    public record TableauDeBord(PatientDto patient, List<RendezVousEnrichi> prochainsRendezVous) {
    }
}