package com.microservices.service_notification.features.notification.service;

import com.microservices.service_notification.features.email.dto.NotificationEmailEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Canal TELEGRAM — stub Telegram Bot API.
 * Pour activer : appeler https://api.telegram.org/bot{token}/sendMessage
 */
@Slf4j
@Service
public class TelegramChannelService implements INotificationChannelService {

    @Value("${notification.telegram.bot-token:}")
    private String botToken;

    @Override
    public String supportedType() {
        return "TELEGRAM";
    }

    @Override
    public void send(NotificationEmailEvent event) {
        String chatId = event.getTelegramChatId();

        if (chatId == null || chatId.isBlank()) {
            log.warn("[Telegram] telegramChatId manquant — notification ignorée");
            return;
        }

        log.info("[Telegram] → chatId={} | message: {}", chatId, event.getMessage());

        if (botToken.isBlank()) {
            log.warn("[Telegram] TELEGRAM_BOT_TOKEN non configuré — stub mode");
            return;
        }

        // TODO: activer Telegram Bot API
        // String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        // RestClient.create().post().uri(url)
        //         .body(Map.of("chat_id", chatId, "text", event.getMessage()))
        //         .retrieve().toBodilessEntity();
        // log.info("[Telegram] ✅ Message envoyé au chatId={}", chatId);
    }
}

