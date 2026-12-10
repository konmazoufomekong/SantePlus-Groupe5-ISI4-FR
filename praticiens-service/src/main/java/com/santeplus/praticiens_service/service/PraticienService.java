package com.santeplus.praticiens_service.service;

import com.santeplus.praticiens_service.erreur.ErreurMetier;
import com.santeplus.praticiens_service.model.Creneau;
import com.santeplus.praticiens_service.model.Praticien;
import com.santeplus.praticiens_service.repository.CreneauRepository;
import com.santeplus.praticiens_service.repository.PraticienRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PraticienService {

    private final PraticienRepository praticienRepository;
    private final CreneauRepository creneauRepository;

    public Praticien creer(Praticien praticien) {
        praticien.setId(null);
        return praticienRepository.save(praticien);
    }

    public Praticien trouver(Long id) {
        return praticienRepository.findById(id).orElseThrow(() ->
                new ErreurMetier(HttpStatus.NOT_FOUND, "PRATICIEN_INTROUVABLE", "Praticien introuvable."));
    }

    public List<Praticien> lister(String specialite) {
        if (specialite == null) {
            return praticienRepository.findAll();
        }
        return praticienRepository.findBySpecialiteIgnoreCase(specialite);
    }

    public Praticien modifier(Long id, Praticien nouveau) {
        Praticien existant = trouver(id);
        existant.setNom(nouveau.getNom());
        existant.setPrenom(nouveau.getPrenom());
        existant.setSpecialite(nouveau.getSpecialite());
        existant.setSite(nouveau.getSite());
        return praticienRepository.save(existant);
    }

    public Creneau creerCreneau(Long praticienId, Creneau creneau) {
        trouver(praticienId);
        creneau.setId(null);
        creneau.setPraticienId(praticienId);
        try {
            return creneauRepository.saveAndFlush(creneau);
        } catch (DataIntegrityViolationException e) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "CRENEAU_DEJA_EXISTANT", "Ce créneau existe déjà.");
        }
    }

    public List<Creneau> listerCreneaux(Long praticienId) {
        trouver(praticienId);
        return creneauRepository.findByPraticienIdOrderByDateAscHeureAsc(praticienId);
    }

    public Creneau trouverCreneau(Long id) {
        return creneauRepository.findById(id).orElseThrow(() ->
                new ErreurMetier(HttpStatus.NOT_FOUND, "CRENEAU_INTROUVABLE", "Créneau introuvable."));
    }
}