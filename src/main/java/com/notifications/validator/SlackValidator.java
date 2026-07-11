package com.notifications.validator;

import com.notifications.message.SlackMessage;

import java.util.ArrayList;
import java.util.List;

public class SlackValidator implements MessageValidator<SlackMessage> {

    @Override
    public ValidationResult validate(SlackMessage message) {
        List<String> errors = new ArrayList<>();

        if (message == null) {
            return ValidationResult.failure("El mensaje de Slack no puede ser nulo");
        }

        if (message.getChannel() == null || message.getChannel().isEmpty()) {
            errors.add("Channel is required");
        }

        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("Content is required");
        }

        return errors.isEmpty() ? ValidationResult.success() : ValidationResult.failure(errors);
    }
}
