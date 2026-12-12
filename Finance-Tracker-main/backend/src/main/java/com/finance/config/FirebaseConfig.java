package com.finance.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;

/**
 * Firebase configuration class.
 * Initializes Firebase Admin SDK and provides Firestore bean.
 */
@Configuration
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${firebase.config.path}")
    private Resource firebaseConfigPath;

    /**
     * Initialize Firebase Admin SDK on application startup.
     * Loads the service account JSON from the classpath or file system.
     */
    @PostConstruct
    public void initFirebase() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                InputStream serviceAccount;
                
                String envConfig = System.getenv("FIREBASE_CREDENTIALS");
                if (envConfig != null && !envConfig.trim().isEmpty()) {
                    logger.info("📂 Loading Firebase config from FIREBASE_CREDENTIALS environment variable");
                    serviceAccount = new java.io.ByteArrayInputStream(envConfig.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                } else {
                    if (!firebaseConfigPath.exists()) {
                        logger.error("❌ Firebase service account file NOT FOUND at: {}", firebaseConfigPath.getDescription());
                        throw new RuntimeException("Firebase service account file not found: " + firebaseConfigPath.getDescription());
                    }
                    logger.info("📂 Loading Firebase config from: {}", firebaseConfigPath.getDescription());
                    serviceAccount = firebaseConfigPath.getInputStream();
                }

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                FirebaseApp.initializeApp(options);
                logger.info("✅ Firebase Admin SDK initialized successfully");
                logger.info("✅ Firestore connection ready");
            }
        } catch (IOException e) {
            logger.error("❌ Failed to initialize Firebase: {}", e.getMessage());
            throw new RuntimeException("Failed to initialize Firebase Admin SDK", e);
        }
    }

    /**
     * Provide Firestore instance as a Spring bean.
     */
    @Bean
    public Firestore firestore() {
        return FirestoreClient.getFirestore();
    }
}

