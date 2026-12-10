package com.santeplus.patients_service.erreur;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(PatientIntrouvableException.class)
    public ResponseEntity<ErreurApi> patientIntrouvable(PatientIntrouvableException e) {
        ErreurApi erreur = new ErreurApi("PATIENT_INTROUVABLE", "Patient introuvable.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erreur);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> requeteInvalide(MethodArgumentNotValidException e) {
        ErreurApi erreur = new ErreurApi("REQUETE_INVALIDE", "Les données envoyées sont invalides.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erreur);
    }
}