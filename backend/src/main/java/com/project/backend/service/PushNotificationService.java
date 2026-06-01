package com.project.backend.service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PushNotificationService {
    private static final Logger logger = LoggerFactory.getLogger(PushNotificationService.class);

    public boolean sendDirectNotification(String targetToken, String title, String body) {
        logger.info("Notification push simulée pour {}: {} - {}", targetToken, title, body);
        return true;
    }

    public boolean sendTopicNotification(String topic, String title, String body) {
        logger.info("Notification push simulée pour le topic {}: {} - {}", topic, title, body);
        return true;
    }
}
