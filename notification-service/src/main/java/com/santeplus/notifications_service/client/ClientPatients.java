package com.santeplus.notifications_service.client;

import com.santeplus.notifications_service.erreur.ErreurMetier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClientPatients {

    private final RestClient patients;

    public ClientPatients(RestClient.Builder builder) {
        this.patients = builder.clone().baseUrl("http://patients-service").build();
    }

    public PatientDto patient(Long id) {
        try {
            return patients.get().uri("/api/patients/{id}", id).retrieve().body(PatientDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ErreurMetier(HttpStatus.NOT_FOUND, "PATIENT_INTROUVABLE", "Patient introuvable.");
        } catch (RestClientException | IllegalStateException e) {
            throw new ErreurMetier(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_INDISPONIBLE",
                    "Le service Patients est indisponible.");
        }
    }
}