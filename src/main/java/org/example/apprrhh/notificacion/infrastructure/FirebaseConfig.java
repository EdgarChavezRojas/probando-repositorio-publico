package org.example.apprrhh.notificacion.infrastructure;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;

@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${firebase.service-account-key:}")
    private String serviceAccountKeyBase64;

    @Value("${firebase.service-account-file:firebase-service-account.json}")
    private String serviceAccountFile;

    @Bean
    public FirebaseMessaging firebaseMessaging() throws Exception {
        if (FirebaseApp.getApps().isEmpty()) {
            GoogleCredentials credentials = getCredentials();

            var options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();

            FirebaseApp.initializeApp(options);
            log.info("Firebase inicializado correctamente");
        }
        return FirebaseMessaging.getInstance();
    }

    private GoogleCredentials getCredentials() throws IOException {
        // Prioridad 1: Variable de entorno con JSON en Base64 (PRODUCCIÓN)
        if (serviceAccountKeyBase64 != null && !serviceAccountKeyBase64.trim().isEmpty()) {
            log.info("Usando credenciales Firebase desde variable de entorno (Base64)");
            byte[] decodedKey = Base64.getDecoder().decode(serviceAccountKeyBase64);
            return GoogleCredentials.fromStream(new ByteArrayInputStream(decodedKey));
        }

        // Prioridad 2: Archivo local (DESARROLLO ÚNICAMENTE)
        log.warn("Usando archivo local de Firebase - NO USAR EN PRODUCCIÓN: {}", serviceAccountFile);
        return GoogleCredentials.fromStream(new FileInputStream(serviceAccountFile));
    }
}