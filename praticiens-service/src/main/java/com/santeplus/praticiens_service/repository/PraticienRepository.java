package com.santeplus.praticiens_service.repository;

import com.santeplus.praticiens_service.model.Praticien;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PraticienRepository extends JpaRepository<Praticien, Long> {

    List<Praticien> findBySpecialiteIgnoreCase(String specialite);
}