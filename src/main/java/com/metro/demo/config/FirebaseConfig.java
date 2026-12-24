package com.metro.demo.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

// So liga o push quando push.credentials (FIREBASE_CREDENTIALS) aponta para o JSON da conta de servico.
@Slf4j
@Configuration
@ConditionalOnExpression("!'${push.credentials:}'.isBlank()")
public class FirebaseConfig {

    @Bean
    public FirebaseMessaging firebaseMessaging(@Value("${push.credentials}") String path) throws IOException {
        try (InputStream in = new FileInputStream(path)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(in))
                    .build();
            FirebaseApp app = FirebaseApp.getApps().stream()
                    .filter(a -> a.getName().equals("push"))
                    .findFirst()
                    .orElseGet(() -> FirebaseApp.initializeApp(options, "push"));
            log.info("Push ligado (Firebase Cloud Messaging)");
            return FirebaseMessaging.getInstance(app);
        }
    }
}
