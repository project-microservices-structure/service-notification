package com.microservices.service_notification.features.notification.service;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Canal SMS — stub Twilio.
 * Pour activer Twilio : ajouter la dep {@code com.twilio.sdk:twilio} et décommenter le code.
 */
@Slf4j
@Service
public class SmsChannelService implements INotificationChannelService {

    @Value("${notification.twilio.account-sid:}")
    private String accountSid;

    @Value("${notification.twilio.auth-token:}")
    private String authToken;

    @Value("${notification.twilio.phone-number:}")
    private String twilioPhoneNumber;

    @Override
    public String supportedType() {
        return "SMS";
    }

    @Override
    public void send(NotificationEmailEvent event) {
        String to = event.getPhoneNumber() != null && !event.getPhoneNumber().isBlank()
                ? event.getPhoneNumber()
                : event.getTo();

        if (to == null || to.isBlank()) {
            log.warn("[SMS] Numéro de téléphone manquant — notification ignorée");
            return;
        }

        log.info("[SMS] → {} | message: {}", to, event.getMessage());

        if (accountSid.isBlank() || authToken.isBlank()) {
            log.warn("[SMS] Twilio non configuré (TWILIO_ACCOUNT_SID / TWILIO_AUTH_TOKEN manquants) — stub mode");
            return;
        }

        // TODO: activer Twilio SDK
        // Twilio.init(accountSid, authToken);
        // Message.creator(
        //         new com.twilio.type.PhoneNumber(to),
        //         new com.twilio.type.PhoneNumber(twilioPhoneNumber),
        //         event.getMessage()
        // ).create();
        // log.info("[SMS] ✅ Envoyé vers {}", to);
    }
}

