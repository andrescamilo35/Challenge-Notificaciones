package com.notifications.validator;

import com.notifications.message.PushMessage;

import java.util.ArrayList;
import java.util.List;

public class PushValidator implements MessageValidator<PushMessage> {

    private static final int MIN_TOKEN_LENGTH = 10;

    @Override
    public ValidationResult validate(PushMessage message) {
        List<String> errors = new ArrayList<>();

        if (message == null) {
            return ValidationResult.failure("El mensaje push no puede ser nulo");
        }

        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("Device token is required");
        } else if (message.getRecipient().length() < MIN_TOKEN_LENGTH) {
            errors.add("Invalid device token format (too short)");
        }

        if (message.getTitle() == null || message.getTitle().isEmpty()) {
            errors.add("Title is required");
        }

        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("Content is required");
        }

        return errors.isEmpty() ? ValidationResult.success() : ValidationResult.failure(errors);
    }
}
