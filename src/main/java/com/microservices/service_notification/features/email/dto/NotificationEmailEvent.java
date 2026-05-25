package com.microservices.service_notification.features.email.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Événement Kafka consommé depuis le topic {@code notification.email}.
 * Produit par service-main via {@code NotificationProducer}.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEmailEvent {

    /** Type de canal : EMAIL, SMS, TELEGRAM, WHATSAPP */
    private String type;

    /** Destinataire (email ou numéro de téléphone selon le type) */
    private String to;

    /** Sujet (email uniquement) */
    private String subject;

    /** Corps du message */
    private String message;

    /** Numéro de téléphone (SMS / WhatsApp) */
    private String phoneNumber;

    /** Chat ID Telegram */
    private String telegramChatId;
}

