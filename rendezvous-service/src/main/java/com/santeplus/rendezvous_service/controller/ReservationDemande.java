package com.santeplus.rendezvous_service.controller;

import jakarta.validation.constraints.NotNull;

public record ReservationDemande(@NotNull Long patientId, @NotNull Long creneauId) {
}