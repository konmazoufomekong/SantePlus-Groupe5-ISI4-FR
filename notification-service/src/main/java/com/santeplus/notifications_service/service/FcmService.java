package com.santeplus.notifications_service.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import jakarta.annotation.PostConstruct;
import java.io.FileInputStream;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FcmService {

    @Value("${fcm.cle-chemin}")
    private String cheminCle;

    @PostConstruct
    public void initialiser() throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            try (FileInputStream cle = new FileInputStream(cheminCle)) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(cle))
                        .build();
                FirebaseApp.initializeApp(options);
            }
        }
    }

    public void envoyer(String tokenAppareil) {
        Message message = Message.builder()
                .setToken(tokenAppareil)
                .setNotification(Notification.builder()
                        .setTitle("SantéPlus")
                        .setBody("Votre rendez-vous a été mis à jour. Ouvrez votre espace patient.")
                        .build())
                .build();
        try {
            String reponse = FirebaseMessaging.getInstance().send(message);
            log.info("Notification FCM envoyée : {}", reponse);
        } catch (FirebaseMessagingException e) {
            throw new IllegalStateException("Échec de l'envoi FCM", e);
        }
    }
}