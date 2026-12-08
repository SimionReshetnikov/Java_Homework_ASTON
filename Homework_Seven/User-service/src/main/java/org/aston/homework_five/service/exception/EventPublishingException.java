package org.aston.homework_five.service.exception;

public class EventPublishingException extends RuntimeException {
    public EventPublishingException(String message) {
        super(message);
    }

    public EventPublishingException(Throwable ex) {
        super(ex);
    }

    public EventPublishingException(String message, Throwable ex) {
        super(message, ex);
    }
}
