package com.microservices.service_notification.features.notification.service;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;

/**
 * Stratégie de canal de notification.
 * Chaque implémentation gère un type de canal (EMAIL, SMS, TELEGRAM, WHATSAPP).
 */
public interface INotificationChannelService {

    /** Type de canal supporté (ex: "EMAIL", "SMS", "TELEGRAM", "WHATSAPP"). */
    String supportedType();

    /** Envoie la notification via ce canal. */
    void send(NotificationEmailEvent event);
}

