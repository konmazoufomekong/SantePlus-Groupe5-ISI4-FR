package com.santeplus.praticiens_service.repository;

import com.santeplus.praticiens_service.model.Creneau;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {

    List<Creneau> findByPraticienIdOrderByDateAscHeureAsc(Long praticienId);
}