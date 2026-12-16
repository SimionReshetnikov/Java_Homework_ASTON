package org.aston.homework_five.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationService.class);
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotification(String email, String operation) {
        String subject;
        String text;

        if ("CREATE".equalsIgnoreCase(operation)) {
            subject = "Создание аккаунта";
            text = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
        } else if ("DELETE".equalsIgnoreCase(operation)) {
            subject = "Удаление аккаунта";
            text = "Здравствуйте! Ваш аккаунт был удалён.";
        } else {
            LOGGER.warn("Неизвестный тип операции: {}. Письмо не сформировано.", operation);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text);

        LOGGER.info("Пытаюсь отправить письмо на {}", email);
        mailSender.send(message);
        LOGGER.info("Письмо ({}) успешно отправлено на адрес {}", operation, email);
    }
}
