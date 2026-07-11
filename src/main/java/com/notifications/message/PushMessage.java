package com.notifications.message;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PushMessage implements NotificationMessage {

    private final String recipient;
    private final String title;
    private final String content;
    private final String imageUrl;
    private final String clickAction;
    private final Map<String, Object> data;
    private final Map<String, Object> metadata;
    private final int badge;
    private final String sound;
    private final String channel;

    private PushMessage(Builder builder) {
        this.recipient = builder.recipient;
        this.title = builder.title;
        this.content = builder.content;
        this.imageUrl = builder.imageUrl;
        this.clickAction = builder.clickAction;
        this.data = Collections.unmodifiableMap(new HashMap<>(builder.data));
        this.metadata = Collections.unmodifiableMap(new HashMap<>(builder.metadata));
        this.badge = builder.badge;
        this.sound = builder.sound;
        this.channel = builder.channel;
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
        return title;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getClickAction() {
        return clickAction;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public int getBadge() {
        return badge;
    }

    public String getSound() {
        return sound;
    }

    public String getChannel() {
        return channel;
    }

    @Override
    public boolean isValid() {
        return NotificationMessage.super.isValid() &&
                title != null && !title.isEmpty() &&
                content != null && !content.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PushMessage that = (PushMessage) o;
        return Objects.equals(recipient, that.recipient) &&
                Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipient, title);
    }

    public static class Builder {
        private String recipient;
        private String title;
        private String content;
        private String imageUrl;
        private String clickAction;
        private Map<String, Object> data = new HashMap<>();
        private Map<String, Object> metadata = new HashMap<>();
        private int badge = 1;
        private String sound = "default";
        private String channel;

        public Builder recipient(String recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public Builder clickAction(String clickAction) {
            this.clickAction = clickAction;
            return this;
        }

        public Builder data(String key, Object value) {
            this.data.put(key, value);
            return this;
        }

        public Builder metadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public Builder badge(int badge) {
            this.badge = badge;
            return this;
        }

        public Builder sound(String sound) {
            this.sound = sound;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        public PushMessage build() {
            Objects.requireNonNull(recipient, "El token de dispositivo es obligatorio");
            Objects.requireNonNull(title, "El título es obligatorio");
            Objects.requireNonNull(content, "El contenido es obligatorio");
            return new PushMessage(this);
        }
    }
}
