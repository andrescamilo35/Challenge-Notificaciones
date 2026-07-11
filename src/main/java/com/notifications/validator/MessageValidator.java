package com.notifications.validator;

import com.notifications.message.NotificationMessage;

public interface MessageValidator<T extends NotificationMessage> {

    ValidationResult validate(T message);

    default boolean isValid(T message) {
        return validate(message).isValid();
    }

    class ValidationResult {
        private final boolean valid;
        private final java.util.List<String> errors;

        private ValidationResult(boolean valid, java.util.List<String> errors) {
            this.valid = valid;
            this.errors = java.util.List.copyOf(errors);
        }

        public static ValidationResult success() {
            return new ValidationResult(true, java.util.List.of());
        }

        public static ValidationResult failure(java.util.List<String> errors) {
            return new ValidationResult(false, errors);
        }

        public static ValidationResult failure(String error) {
            return new ValidationResult(false, java.util.List.of(error));
        }

        public boolean isValid() {
            return valid;
        }

        public java.util.List<String> getErrors() {
            return errors;
        }

        public String getErrorMessage() {
            return String.join(", ", errors);
        }
    }
}
