package com.santeplus.notifications_service.repository;

import com.santeplus.notifications_service.model.Envoi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvoiRepository extends JpaRepository<Envoi, Long> {
}