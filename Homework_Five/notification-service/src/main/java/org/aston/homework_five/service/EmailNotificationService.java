package org.aston.homework_five.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationService.class);

    public void sendNotification(String email, String operation) {
        String text;

        if ("CREATE".equalsIgnoreCase(operation)) {
            text = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
        } else if ("DELETE".equalsIgnoreCase(operation)) {
            text = "Здравствуйте! Ваш аккаунт был удалён.";
        } else {
            LOGGER.warn("Неизвестный тип операции: {}. Письмо не сформировано.", operation);
            return;
        }

        LOGGER.info("Письмо отправлено на почту: {}", email);
        LOGGER.info("Текст письма: {}", text);
    }
}
