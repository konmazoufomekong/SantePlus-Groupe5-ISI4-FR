package com.santeplus.composite_service.client;

import com.santeplus.composite_service.dto.Dto.PatientDto;
import com.santeplus.composite_service.dto.Dto.PraticienDto;
import com.santeplus.composite_service.dto.Dto.RendezVousDto;
import com.santeplus.composite_service.erreur.ErreurMetier;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClientServices {

    private final RestClient patients;
    private final RestClient praticiens;
    private final RestClient rendezvous;

    public ClientServices(RestClient.Builder builder) {
        this.patients = builder.clone().baseUrl("http://patients-service").build();
        this.praticiens = builder.clone().baseUrl("http://praticiens-service").build();
        this.rendezvous = builder.clone().baseUrl("http://rendezvous-service").build();
    }

    public PatientDto patient(Long id) {
        return appeler(() -> patients.get().uri("/api/patients/{id}", id)
                .retrieve().body(PatientDto.class), "PATIENT_INTROUVABLE");
    }

    public PraticienDto praticien(Long id) {
        return appeler(() -> praticiens.get().uri("/api/praticiens/{id}", id)
                .retrieve().body(PraticienDto.class), "PRATICIEN_INTROUVABLE");
    }

    public List<RendezVousDto> rendezVous(Long patientId, String statut, String du, String au) {
        return appeler(() -> rendezvous.get().uri(uri -> {
            uri.path("/api/rendezvous").queryParam("patientId", patientId);
            if (statut != null) {
                uri.queryParam("statut", statut);
            }
            if (du != null) {
                uri.queryParam("du", du);
            }
            if (au != null) {
                uri.queryParam("au", au);
            }
            return uri.build();
        }).retrieve().body(new ParameterizedTypeReference<List<RendezVousDto>>() {
        }), "RESSOURCE_INTROUVABLE");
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