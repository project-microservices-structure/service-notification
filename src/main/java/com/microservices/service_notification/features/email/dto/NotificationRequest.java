package com.microservices.service_notification.features.email.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    private String type;

    private String to;

    private String subject;

    private String message;

    private String phoneNumber;

    private String telegramChatId;

}