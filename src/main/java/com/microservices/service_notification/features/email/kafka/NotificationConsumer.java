package com.microservices.service_notification.features.email.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import com.microservices.service_notification.features.notification.router.NotificationChannelRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationChannelRouter notificationChannelRouter;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "notification.email",
            groupId = "notification-group"
    )
    public void consume(String message) {
        log.info("[Kafka←MAIN] Message reçu sur notification.email : {}", message);

        try {
            NotificationEmailEvent event = objectMapper.readValue(message, NotificationEmailEvent.class);
            notificationChannelRouter.route(event);
        } catch (IllegalArgumentException e) {
            log.error("[Kafka←MAIN] Notification rejetée — type invalide : {}", e.getMessage());
        } catch (Exception e) {
            log.error("[Kafka←MAIN] Impossible de parser le message Kafka : {}", e.getMessage(), e);
        }
    }
}
