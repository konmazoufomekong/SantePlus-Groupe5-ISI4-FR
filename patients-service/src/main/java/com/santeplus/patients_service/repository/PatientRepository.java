package com.santeplus.patients_service.repository;

import com.santeplus.patients_service.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}