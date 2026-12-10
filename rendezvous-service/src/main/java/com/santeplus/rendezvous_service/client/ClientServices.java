package com.santeplus.rendezvous_service.client;

import com.santeplus.rendezvous_service.erreur.ErreurMetier;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClientServices {

    private final RestClient patients;
    private final RestClient praticiens;

    public ClientServices(RestClient.Builder builder) {
        this.patients = builder.clone().baseUrl("http://patients-service").build();
        this.praticiens = builder.clone().baseUrl("http://praticiens-service").build();
    }

    public PatientDto patient(Long id) {
        return appeler(() -> patients.get().uri("/api/patients/{id}", id)
                .retrieve().body(PatientDto.class), "PATIENT_INTROUVABLE");
    }

    public CreneauDto creneau(Long id) {
        return appeler(() -> praticiens.get().uri("/api/creneaux/{id}", id)
                .retrieve().body(CreneauDto.class), "CRENEAU_INTROUVABLE");
    }

    private <T> T appeler(Supplier<T> appel, String codeIntrouvable) {
        try {
            return appel.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ErreurMetier(HttpStatus.NOT_FOUND, codeIntrouvable, "Ressource introuvable.");
        } catch (RestClientException | IllegalStateException e) {
            throw new ErreurMetier(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_INDISPONIBLE",
                    "Un service nécessaire est indisponible.");
        }
    }
}