package com.santeplus.patients_service.service;

import com.santeplus.patients_service.erreur.PatientIntrouvableException;
import com.santeplus.patients_service.model.Patient;
import com.santeplus.patients_service.repository.PatientRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository repository;

    public Patient creer(Patient patient) {
        patient.setId(null);
        if (patient.getStatut() == null) {
            patient.setStatut("ACTIF");
        }
        return repository.save(patient);
    }

    public Patient trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new PatientIntrouvableException(id));
    }

    public List<Patient> lister() {
        return repository.findAll();
    }

    public Patient modifier(Long id, Patient nouveau) {
        Patient existant = trouver(id);
        existant.setNom(nouveau.getNom());
        existant.setPrenom(nouveau.getPrenom());
        existant.setDateNaissance(nouveau.getDateNaissance());
        existant.setTelephone(nouveau.getTelephone());
        existant.setCourriel(nouveau.getCourriel());
        if (nouveau.getStatut() != null) {
            existant.setStatut(nouveau.getStatut());
        }
        return repository.save(existant);
    }
}