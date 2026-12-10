package com.santeplus.rendezvous_service.repository;

import com.santeplus.rendezvous_service.model.RendezVous;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    List<RendezVous> findByPatientId(Long patientId);

    List<RendezVous> findByCreneauIdInAndStatut(List<Long> creneauIds, String statut);
}