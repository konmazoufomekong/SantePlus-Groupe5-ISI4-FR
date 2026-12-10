package com.santeplus.patients_service.erreur;

public class PatientIntrouvableException extends RuntimeException {

    public PatientIntrouvableException(Long id) {
        super("Patient introuvable : " + id);
    }
}