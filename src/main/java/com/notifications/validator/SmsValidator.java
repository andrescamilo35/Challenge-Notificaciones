package com.notifications.validator;

import com.notifications.message.SmsMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class SmsValidator implements MessageValidator<SmsMessage> {

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+[1-9]\\d{1,14}$"
    );

    private static final int MAX_SMS_LENGTH = 1600;

    @Override
    public ValidationResult validate(SmsMessage message) {
        List<String> errors = new ArrayList<>();

        if (message == null) {
            return ValidationResult.failure("SMS message cannot be null");
        }

        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("Recipient phone number is required");
        } else if (!PHONE_PATTERN.matcher(message.getRecipient()).matches()) {
            errors.add("Invalid phone number format (must be E.164): " + message.getRecipient());
        }

        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("Content is required");
        } else if (message.getContent().length() > MAX_SMS_LENGTH) {
            errors.add("Content exceeds maximum length of " + MAX_SMS_LENGTH + " characters");
        }

        return errors.isEmpty() ? ValidationResult.success() : ValidationResult.failure(errors);
    }
}
