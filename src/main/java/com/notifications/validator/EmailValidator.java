package com.notifications.validator;

import com.notifications.message.EmailMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class EmailValidator implements MessageValidator<EmailMessage> {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );

    @Override
    public ValidationResult validate(EmailMessage message) {
        List<String> errors = new ArrayList<>();

        if (message == null) {
            return ValidationResult.failure("Email message cannot be null");
        }

        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("Recipient email is required");
        } else if (!EMAIL_PATTERN.matcher(message.getRecipient()).matches()) {
            errors.add("Invalid email format: " + message.getRecipient());
        }

        if (message.getSubject() == null || message.getSubject().isEmpty()) {
            errors.add("Subject is required");
        }

        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("Content is required");
        }

        if (message.getReplyTo() != null && !message.getReplyTo().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(message.getReplyTo()).matches()) {
                errors.add("Invalid reply-to email format: " + message.getReplyTo());
            }
        }

        for (String cc : message.getCcRecipients()) {
            if (!EMAIL_PATTERN.matcher(cc).matches()) {
                errors.add("Invalid CC email format: " + cc);
            }
        }

        for (String bcc : message.getBccRecipients()) {
            if (!EMAIL_PATTERN.matcher(bcc).matches()) {
                errors.add("Invalid BCC email format: " + bcc);
            }
        }

        return errors.isEmpty() ? ValidationResult.success() : ValidationResult.failure(errors);
    }
}
