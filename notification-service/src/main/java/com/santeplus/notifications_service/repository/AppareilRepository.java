package com.santeplus.notifications_service.repository;

import com.santeplus.notifications_service.model.Appareil;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppareilRepository extends JpaRepository<Appareil, Long> {
}