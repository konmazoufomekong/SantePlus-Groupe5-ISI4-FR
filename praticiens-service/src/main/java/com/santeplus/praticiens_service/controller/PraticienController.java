package com.santeplus.praticiens_service.controller;

import com.santeplus.praticiens_service.model.Creneau;
import com.santeplus.praticiens_service.model.Praticien;
import com.santeplus.praticiens_service.service.PraticienService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PraticienController {

    private final PraticienService service;

    @PostMapping("/api/praticiens")
    @ResponseStatus(HttpStatus.CREATED)
    public Praticien creer(@Valid @RequestBody Praticien praticien) {
        return service.creer(praticien);
    }

    @PutMapping("/api/praticiens/{id}")
    public Praticien modifier(@PathVariable Long id, @Valid @RequestBody Praticien praticien) {
        return service.modifier(id, praticien);
    }

    @GetMapping("/api/praticiens/{id}")
    public Praticien trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @GetMapping("/api/praticiens")
    public List<Praticien> lister(@RequestParam(required = false) String specialite) {
        return service.lister(specialite);
    }

    @PostMapping("/api/praticiens/{id}/creneaux")
    @ResponseStatus(HttpStatus.CREATED)
    public Creneau creerCreneau(@PathVariable Long id, @Valid @RequestBody Creneau creneau) {
        return service.creerCreneau(id, creneau);
    }

    @GetMapping("/api/praticiens/{id}/creneaux")
    public List<Creneau> listerCreneaux(@PathVariable Long id) {
        return service.listerCreneaux(id);
    }

    @GetMapping("/api/creneaux/{id}")
    public Creneau trouverCreneau(@PathVariable Long id) {
        return service.trouverCreneau(id);
    }
}