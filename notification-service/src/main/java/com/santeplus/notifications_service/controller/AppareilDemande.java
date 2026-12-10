package com.santeplus.notifications_service.controller;

import jakarta.validation.constraints.NotBlank;

public record AppareilDemande(@NotBlank String fcmToken) {
}