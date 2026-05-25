package com.microservices.service_notification.features.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${notification.mail.from:noreply@example.com}")
    private String from;

    /**
     * Envoie un email texte simple.
     */
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        log.info("[EmailService] Email texte envoyé à {}", to);
    }

    /**
     * Envoie un email HTML.
     *
     * @param to       Destinataire
     * @param subject  Sujet
     * @param htmlBody Corps HTML
     */
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("[EmailService] Email HTML envoyé à {}", to);
        } catch (MessagingException e) {
            log.error("[EmailService] Erreur envoi HTML à {} : {}", to, e.getMessage(), e);
            throw new RuntimeException("Erreur envoi email HTML : " + e.getMessage(), e);
        }
    }
}
