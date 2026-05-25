package com.microservices.service_notification.features.notification.router;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import com.microservices.service_notification.features.notification.service.INotificationChannelService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Router central qui délègue chaque notification au bon canal
 * en fonction du champ {@code type} de l'événement.
 *
 * <p>Les canaux disponibles sont auto-détectés via l'injection de
 * {@code List<INotificationChannelService>} (pattern Strategy).</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationChannelRouter {

    private final List<INotificationChannelService> channelServices;

    /** Map type (majuscule) → service correspondant, construite au démarrage. */
    private Map<String, INotificationChannelService> channelMap;

    @PostConstruct
    public void init() {
        channelMap = channelServices.stream()
                .collect(Collectors.toMap(
                        s -> s.supportedType().toUpperCase(),
                        s -> s
                ));
        log.info("[NotificationRouter] Canaux enregistrés : {}", channelMap.keySet());
    }

    /**
     * Route l'événement vers le service du canal correspondant à {@code event.getType()}.
     *
     * @throws IllegalArgumentException si le type est inconnu (aucun fallback silencieux vers email !)
     */
    public void route(NotificationEmailEvent event) {
        String rawType = event.getType();
        String type    = rawType != null ? rawType.trim().toUpperCase() : null;

        if (type == null || type.isBlank()) {
            log.error("[NotificationRouter] Le champ 'type' est obligatoire mais absent — notification rejetée");
            throw new IllegalArgumentException("Le champ 'type' est obligatoire (EMAIL, SMS, TELEGRAM, WHATSAPP)");
        }

        INotificationChannelService service = channelMap.get(type);

        if (service == null) {
            log.error("[NotificationRouter] Type '{}' non supporté. Canaux disponibles : {}", type, channelMap.keySet());
            throw new IllegalArgumentException("Type de notification non supporté : " + type +
                    ". Types disponibles : " + channelMap.keySet());
        }

        log.info("[NotificationRouter] → Canal {} | to={}", type, event.getTo());
        service.send(event);
    }
}

