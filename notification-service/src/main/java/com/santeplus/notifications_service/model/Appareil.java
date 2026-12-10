package com.santeplus.notifications_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "appareil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Appareil {

    @Id
    private Long patientId;

    private String fcmToken;
}