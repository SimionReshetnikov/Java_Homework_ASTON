package org.aston.homework_five_test;

import org.aston.core.UserEvent;
import org.aston.homework_five.NotificationServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest(
        classes = NotificationServiceApplication.class,
        properties = {
                "spring.cloud.config.enabled=false",
                "spring.config.import=",
                "spring.autoconfigure.exclude=org.springframework.cloud.config.client.ConfigServerConfigDataAutoConfiguration",
                "spring.kafka.bootstrap-servers=localhost:9092",
                "spring.kafka.consumer.bootstrap-servers=localhost:9092",
                "spring.kafka.consumer.group-id=test-group",
                "spring.kafka.consumer.auto-offset-reset=earliest",
                "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
                "spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer",
                "spring.kafka.consumer.properties.spring.json.trusted.packages=org.aston.core",
                "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
                "app.kafka.topic=user-create-or-delete-test-events-topic",
                "spring.mail.host=localhost",
                "spring.mail.port=25",
                "spring.mail.username=test@example.com",
                "spring.mail.password=test-password"
        }
)
@Testcontainers
public class EmailNotificationIntegrationTest {
    private static final String TEST_TOPIC = "user-create-or-delete-test-events-topic";

    @Container
    static ConfluentKafkaContainer kafka = new ConfluentKafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.producer.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
        registry.add("app.kafka.topic", () -> TEST_TOPIC);
    }

    @MockitoBean
    private JavaMailSender mailSender;

    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Test
    void whenCreateEventReceived_thenSendWelcomeEmail() throws Exception {
        UserEvent event = new UserEvent("CREATE", 1L, "Test User", "test@example.com");

        kafkaTemplate.send(TEST_TOPIC, event).get(5, TimeUnit.SECONDS);
        verify(mailSender, timeout(10000)).send(argThat((SimpleMailMessage message) ->
                message.getTo() != null &&
                        message.getTo().length > 0 &&
                        "test@example.com".equals(message.getTo()[0]) &&
                        "Создание аккаунта".equals(message.getSubject()) &&
                        message.getText() != null &&
                        message.getText().contains("успешно создан")
        ));
    }

    @Test
    void whenDeleteEventReceived_thenSendGoodbyeEmail() throws Exception {
        UserEvent event = new UserEvent("DELETE", 2L, "DeleteUser", "delete@example.com");

        kafkaTemplate.send(TEST_TOPIC, event).get(5, TimeUnit.SECONDS);

        verify(mailSender, timeout(10000)).send(argThat((SimpleMailMessage message) ->
                message.getTo() != null &&
                        message.getTo().length > 0 &&
                        "delete@example.com".equals(message.getTo()[0]) &&
                        "Удаление аккаунта".equals(message.getSubject()) &&
                        message.getText() != null &&
                        message.getText().contains("был удалён")
        ));
    }
}