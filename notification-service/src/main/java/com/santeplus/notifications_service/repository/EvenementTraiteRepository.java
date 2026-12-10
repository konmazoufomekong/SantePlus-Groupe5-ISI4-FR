package com.santeplus.notifications_service.repository;

import com.santeplus.notifications_service.model.EvenementTraite;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, UUID> {
}