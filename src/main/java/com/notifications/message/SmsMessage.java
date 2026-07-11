package com.notifications.message;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SmsMessage implements NotificationMessage {

    private final String recipient;
    private final String content;
    private final String senderId;
    private final Map<String, Object> metadata;

    private SmsMessage(Builder builder) {
        this.recipient = builder.recipient;
        this.content = builder.content;
        this.senderId = builder.senderId;
        this.metadata = Collections.unmodifiableMap(new HashMap<>(builder.metadata));
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String getRecipient() {
        return recipient;
    }

    @Override
    public String getContent() {
        return content;
    }

    @Override
    public String getSubject() {
        return null;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public String getSenderId() {
        return senderId;
    }

    @Override
    public boolean isValid() {
        return NotificationMessage.super.isValid() &&
                isValidPhoneNumber(recipient) &&
                content != null && !content.isEmpty() &&
                content.length() <= 1600;
    }

    private boolean isValidPhoneNumber(String phone) {
        if (phone == null) return false;
        String phoneRegex = "^\\+[1-9]\\d{1,14}$";
        return phone.matches(phoneRegex);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SmsMessage that = (SmsMessage) o;
        return Objects.equals(recipient, that.recipient) &&
                Objects.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipient, content);
    }

    public static class Builder {
        private String recipient;
        private String content;
        private String senderId;
        private Map<String, Object> metadata = new HashMap<>();

        public Builder recipient(String recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder senderId(String senderId) {
            this.senderId = senderId;
            return this;
        }

        public Builder metadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public SmsMessage build() {
            Objects.requireNonNull(recipient, "El número de teléfono del destinatario es obligatorio");
            Objects.requireNonNull(content, "El contenido es obligatorio");
            return new SmsMessage(this);
        }
    }
}
