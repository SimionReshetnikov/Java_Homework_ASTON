package org.aston.homework_five.service;

import jakarta.transaction.Transactional;
import org.aston.core.UserEvent;
import org.aston.homework_five.DTO.request.UserRequestDto;
import org.aston.homework_five.DTO.response.UserResponseDto;
import org.aston.homework_five.model.User;
import org.aston.homework_five.repository.UserRepository;
import org.aston.homework_five.service.exception.EventPublishingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Autowired
    public UserService(UserRepository userRepository, KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.userRepository = userRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public UserResponseDto saveUser(UserRequestDto userRequestDTO) {
        User saveUser = new User(userRequestDTO.getName(), userRequestDTO.getEmail(), userRequestDTO.getAge());
        User saved = userRepository.save(saveUser);
        UserEvent userEvent = new UserEvent("CREATE", saved.getId(), saved.getName(), saved.getEmail());
        sendUserEvent(userEvent);

        UserResponseDto result = new UserResponseDto(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getAge(),
                saved.getCreatedAt()
        );
        LOGGER.info("Пользователь c id {} успешно создан.", result.getId());
        return result;
    }

    @Transactional
    public Optional<UserResponseDto> updateUser(long id, UserRequestDto updateUser) {
        Optional<User> currentUserOpt = userRepository.findById(id);
        if (currentUserOpt.isEmpty()) {
            loggingMessageEmptyUserById(id);
            return Optional.empty();
        }

        User currentUser = currentUserOpt.get();
        currentUser.setName(updateUser.getName());
        currentUser.setAge(updateUser.getAge());
        currentUser.setEmail(updateUser.getEmail());

        LOGGER.info("Пользователь с id {} успешно изменен.", id);

        return Optional.of(new UserResponseDto(
                currentUser.getId(),
                currentUser.getName(),
                currentUser.getEmail(),
                currentUser.getAge(),
                currentUser.getCreatedAt()
        ));
    }

    public Optional<UserResponseDto> findById(long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            loggingMessageEmptyUserById(id);
            return Optional.empty();
        }

        User currentUser = user.get();
        LOGGER.info("Пользователь с id {} найден.", currentUser);

        return Optional.of(new UserResponseDto(
                currentUser.getId(),
                currentUser.getName(),
                currentUser.getEmail(),
                currentUser.getAge(),
                currentUser.getCreatedAt()
        ));
    }

    public List<UserResponseDto> findAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(u -> new UserResponseDto(u.getId(), u.getName(), u.getEmail(), u.getAge(), u.getCreatedAt()))
                .toList();
    }

    @Transactional
    public boolean deleteUser(long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            loggingMessageEmptyUserById(id);
            return false;
        }
        User user = userOpt.get();
        UserEvent userEvent = new UserEvent("DELETE", user.getId(), user.getName(), user.getEmail());
        sendUserEvent(userEvent);

        userRepository.deleteById(id);
        LOGGER.info("Пользователь с id {} успешно удален.", id);
        return true;
    }

    private void loggingMessageEmptyUserById(long id) {
        LOGGER.warn("Пользователь с id {} не найден.", id);
    }

    private void sendUserEvent(UserEvent userEvent) {
        String action = userEvent.getAction();
        try {
            SendResult<String, UserEvent> result =
                    kafkaTemplate.send("user-create-or-delete-events-topic", userEvent).get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            LOGGER.error("Отправка события {} в kafka была прервана. Ошибка {}", action, ex.getMessage());
            throw new EventPublishingException("Отправка события в kafka была прервана: ", ex);
        } catch (Exception ex) {
            LOGGER.error("Ошибка при отправке события {} в kafka. Ошибка {}", action, ex.getMessage());
            throw new EventPublishingException("Ошибка при отправке события в kafka: ", ex);
        }
    }
}
