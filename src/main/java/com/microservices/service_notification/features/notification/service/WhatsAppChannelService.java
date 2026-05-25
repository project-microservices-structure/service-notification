package com.microservices.service_notification.features.notification.service;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Canal WHATSAPP — Meta WhatsApp Cloud API.
 *
 * POST https://graph.facebook.com/v18.0/{PHONE_NUMBER_ID}/messages
 */
@Slf4j
@Service
public class WhatsAppChannelService implements INotificationChannelService {

    private final RestClient restClient;

    @Value("${notification.whatsapp.access-token:}")
    private String accessToken;

    @Value("${notification.whatsapp.phone-number-id:}")
    private String phoneNumberId;

    public WhatsAppChannelService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Override
    public String supportedType() {
        return "WHATSAPP";
    }

    @Override
    public void send(NotificationEmailEvent event) {
        String to = event.getPhoneNumber() != null && !event.getPhoneNumber().isBlank()
                ? event.getPhoneNumber()
                : event.getTo();

        if (to == null || to.isBlank()) {
            log.warn("[WhatsApp] Numéro de téléphone manquant — notification ignorée");
            return;
        }

        log.info("[WhatsApp] → {} | message: {}", to, event.getMessage());

        if (accessToken == null || accessToken.isBlank()) {
            log.warn("[WhatsApp] WHATSAPP_ACCESS_TOKEN non configuré — stub mode");
            return;
        }

        if (phoneNumberId == null || phoneNumberId.isBlank()) {
            log.warn("[WhatsApp] WHATSAPP_PHONE_NUMBER_ID non configuré — stub mode");
            return;
        }

        try {
            String url = "https://graph.facebook.com/v25.0/" + phoneNumberId + "/messages";

            Map<String, Object> body = Map.of(
                    "messaging_product", "whatsapp",
                    "to", to,
                    "type", "text",
                    "text", Map.of(
                            "body", event.getMessage()
                    )
            );

            String response = restClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            log.info("[WhatsApp] Response: {}", response);
            log.info("[WhatsApp] ✅ Message envoyé vers {}", to);

        } catch (Exception e) {
            log.error("[WhatsApp] ❌ Erreur lors de l'envoi vers {} : {}", to, e.getMessage(), e);
        }
    }
}