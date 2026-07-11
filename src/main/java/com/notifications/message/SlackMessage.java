package com.notifications.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SlackMessage implements NotificationMessage {

    private final String recipient;
    private final String content;
    private final String channel;
    private final String username;
    private final String iconEmoji;
    private final List<SlackAttachment> attachments;
    private final List<SlackBlock> blocks;
    private final Map<String, Object> metadata;

    private SlackMessage(Builder builder) {
        this.recipient = builder.recipient;
        this.content = builder.content;
        this.channel = builder.channel;
        this.username = builder.username;
        this.iconEmoji = builder.iconEmoji;
        this.attachments = Collections.unmodifiableList(new ArrayList<>(builder.attachments));
        this.blocks = Collections.unmodifiableList(new ArrayList<>(builder.blocks));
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

    public String getChannel() {
        return channel;
    }

    public String getUsername() {
        return username;
    }

    public String getIconEmoji() {
        return iconEmoji;
    }

    public List<SlackAttachment> getAttachments() {
        return attachments;
    }

    public List<SlackBlock> getBlocks() {
        return blocks;
    }

    @Override
    public boolean isValid() {
        return content != null && !content.isEmpty() &&
                (channel != null && !channel.isEmpty());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SlackMessage that = (SlackMessage) o;
        return Objects.equals(channel, that.channel) &&
                Objects.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(channel, content);
    }

    public static class Builder {
        private String recipient;
        private String content;
        private String channel;
        private String username;
        private String iconEmoji;
        private List<SlackAttachment> attachments = new ArrayList<>();
        private List<SlackBlock> blocks = new ArrayList<>();
        private Map<String, Object> metadata = new HashMap<>();

        public Builder recipient(String recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder iconEmoji(String iconEmoji) {
            this.iconEmoji = iconEmoji;
            return this;
        }

        public Builder addAttachment(SlackAttachment attachment) {
            this.attachments.add(attachment);
            return this;
        }

        public Builder addBlock(SlackBlock block) {
            this.blocks.add(block);
            return this;
        }

        public Builder metadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public SlackMessage build() {
            Objects.requireNonNull(channel, "El canal es obligatorio");
            Objects.requireNonNull(content, "El contenido es obligatorio");
            return new SlackMessage(this);
        }
    }

    public record SlackAttachment(String color, String title, String text, String pretext) {
        public SlackAttachment {
            Objects.requireNonNull(title, "El título es obligatorio");
        }
    }

    public record SlackBlock(String type, String text) {
        public SlackBlock {
            Objects.requireNonNull(type, "El tipo es obligatorio");
            Objects.requireNonNull(text, "El texto es obligatorio");
        }
    }
}
