package com.santeplus.notifications_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EvenementListener {

    private final TraitementService traitementService;

    @RabbitListener(queues = "notifications.rdv")
    public void recevoir(String message) {
        traitementService.traiter(message);
    }
}