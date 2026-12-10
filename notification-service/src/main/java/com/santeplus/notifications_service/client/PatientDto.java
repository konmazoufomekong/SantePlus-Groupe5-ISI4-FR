package com.santeplus.notifications_service.client;

public record PatientDto(Long id, String nom, String prenom, String dateNaissance,
                         String telephone, String courriel, String statut) {
}