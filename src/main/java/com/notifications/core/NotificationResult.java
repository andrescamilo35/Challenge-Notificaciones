package com.notifications.core;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class NotificationResult {

    private final String notificationId;
    private final boolean success;
    private final String channel;
    private final String provider;
    private final Instant timestamp;
    private final String errorMessage;
    private final String errorCode;
    private final int attemptCount;

    private NotificationResult(Builder builder) {
        this.notificationId = builder.notificationId;
        this.success = builder.success;
        this.channel = builder.channel;
        this.provider = builder.provider;
        this.timestamp = builder.timestamp;
        this.errorMessage = builder.errorMessage;
        this.errorCode = builder.errorCode;
        this.attemptCount = builder.attemptCount;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static NotificationResult success(String channel, String provider) {
        return builder()
                .success(true)
                .channel(channel)
                .provider(provider)
                .build();
    }

    public static NotificationResult failure(String channel, String provider, String errorMessage, String errorCode) {
        return builder()
                .success(false)
                .channel(channel)
                .provider(provider)
                .errorMessage(errorMessage)
                .errorCode(errorCode)
                .build();
    }

    public String getNotificationId() {
        return notificationId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getChannel() {
        return channel;
    }

    public String getProvider() {
        return provider;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationResult that = (NotificationResult) o;
        return Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationId);
    }

    @Override
    public String toString() {
        return "NotificationResult{" +
                "notificationId='" + notificationId + '\'' +
                ", success=" + success +
                ", channel='" + channel + '\'' +
                ", provider='" + provider + '\'' +
                ", timestamp=" + timestamp +
                ", errorMessage='" + errorMessage + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", attemptCount=" + attemptCount +
                '}';
    }

    public static class Builder {
        private String notificationId = UUID.randomUUID().toString();
        private boolean success;
        private String channel;
        private String provider;
        private Instant timestamp = Instant.now();
        private String errorMessage;
        private String errorCode;
        private int attemptCount = 1;

        public Builder notificationId(String notificationId) {
            this.notificationId = notificationId;
            return this;
        }

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        public Builder provider(String provider) {
            this.provider = provider;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder attemptCount(int attemptCount) {
            this.attemptCount = attemptCount;
            return this;
        }

        public NotificationResult build() {
            Objects.requireNonNull(channel, "El canal es obligatorio");
            Objects.requireNonNull(provider, "El proveedor es obligatorio");
            return new NotificationResult(this);
        }
    }
}
