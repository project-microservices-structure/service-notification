package com.microservices.service_notification.features.notification.service;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import com.microservices.service_notification.features.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Canal EMAIL — utilise Spring Mail (SMTP Gmail).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailChannelService implements INotificationChannelService {

    private final EmailService emailService;

    @Override
    public String supportedType() {
        return "EMAIL";
    }

    @Override
    public void send(NotificationEmailEvent event) {
        String to      = event.getTo();
        String subject = event.getSubject() != null ? event.getSubject() : "(sans objet)";
        String body    = event.getMessage() != null ? event.getMessage() : "";

        if (to == null || to.isBlank()) {
            log.warn("[Email] Destinataire manquant — notification ignorée");
            return;
        }

        log.info("[Email] → {} | sujet: {}", to, subject);
        emailService.sendEmail(to, subject, body);
        log.info("[Email] ✅ Envoyé vers {}", to);
    }
}

