package org.aston.homework_five.handler;

import org.aston.core.UserEvent;
import org.aston.homework_five.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "user-create-or-delete-events-topic")
public class UserCreateOfDeleteEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserCreateOfDeleteEventHandler.class);
    private final EmailNotificationService emailNotificationService;

    public UserCreateOfDeleteEventHandler(EmailNotificationService emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    @KafkaHandler
    public void handleUserEvent(UserEvent userEvent) {
        LOGGER.info("Получено событие из Kafka: {}", userEvent);
        emailNotificationService.sendNotification(userEvent.getEmail(), userEvent.getAction());
    }
}
