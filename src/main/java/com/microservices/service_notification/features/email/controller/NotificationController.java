package com.microservices.service_notification.features.email.controller;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import com.microservices.service_notification.features.email.dto.NotificationRequest;
import com.microservices.service_notification.features.notification.router.NotificationChannelRouter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Envoi de notifications (EMAIL, SMS, TELEGRAM, WHATSAPP)")
public class NotificationController {

    private final NotificationChannelRouter notificationChannelRouter;

    // ─────────────────────────────────────────────────────────────────────────
    // Endpoint générique — le champ `type` détermine le canal
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/send")
    @Operation(
            summary = "Envoyer une notification",
            description = """
                    Envoie une notification sur le canal indiqué par le champ **type**.
                    
                    | type      | Canal              | Champs requis                |
                    |-----------|--------------------|------------------------------|
                    | EMAIL     | SMTP Gmail         | to, subject, message         |
                    | SMS       | Twilio (stub)      | phoneNumber, message         |
                    | TELEGRAM  | Telegram Bot (stub)| telegramChatId, message      |
                    | WHATSAPP  | Meta API (stub)    | phoneNumber, message         |
                    """
    )
    public ResponseEntity<Map<String, String>> send(@Valid @RequestBody NotificationRequest request) {
        NotificationEmailEvent event = new NotificationEmailEvent(
                request.getType(),
                request.getTo(),
                request.getSubject(),
                request.getMessage(),
                request.getPhoneNumber(),
                request.getTelegramChatId()
        );
        notificationChannelRouter.route(event);
        return ResponseEntity.accepted().body(Map.of(
                "status", "SENT",
                "type",   request.getType() != null ? request.getType() : "?",
                "to",     request.getTo() != null ? request.getTo() : ""
        ));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raccourcis par canal
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/email")
    @Operation(summary = "Envoyer un email", description = "Canal EMAIL via SMTP Gmail.")
    public ResponseEntity<Map<String, String>> sendEmail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String message
    ) {
        notificationChannelRouter.route(
                new NotificationEmailEvent("EMAIL", to, subject, message, null, null)
        );
        return ResponseEntity.accepted().body(Map.of("status", "SENT", "type", "EMAIL", "to", to));
    }

    @PostMapping("/sms")
    @Operation(summary = "Envoyer un SMS (stub Twilio)", description = "Canal SMS — Twilio non configuré par défaut.")
    public ResponseEntity<Map<String, String>> sendSms(
            @RequestParam String phoneNumber,
            @RequestParam String message
    ) {
        notificationChannelRouter.route(
                new NotificationEmailEvent("SMS", phoneNumber, null, message, phoneNumber, null)
        );
        return ResponseEntity.accepted().body(Map.of("status", "PROCESSED", "type", "SMS", "to", phoneNumber));
    }

    @PostMapping("/telegram")
    @Operation(summary = "Envoyer un message Telegram (stub)", description = "Canal TELEGRAM — Telegram Bot API non configuré par défaut.")
    public ResponseEntity<Map<String, String>> sendTelegram(
            @RequestParam String chatId,
            @RequestParam String message
    ) {
        notificationChannelRouter.route(
                new NotificationEmailEvent("TELEGRAM", null, null, message, null, chatId)
        );
        return ResponseEntity.accepted().body(Map.of("status", "PROCESSED", "type", "TELEGRAM", "chatId", chatId));
    }

    @PostMapping("/whatsapp")
    @Operation(summary = "Envoyer un message WhatsApp (stub)", description = "Canal WHATSAPP — Meta WhatsApp Cloud API non configuré par défaut.")
    public ResponseEntity<Map<String, String>> sendWhatsApp(
            @RequestParam String phoneNumber,
            @RequestParam String message
    ) {
        notificationChannelRouter.route(
                new NotificationEmailEvent("WHATSAPP", phoneNumber, null, message, phoneNumber, null)
        );
        return ResponseEntity.accepted().body(Map.of("status", "PROCESSED", "type", "WHATSAPP", "to", phoneNumber));
    }
}
