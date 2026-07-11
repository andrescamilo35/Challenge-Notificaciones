package com.notifications.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class EmailMessage implements NotificationMessage {

    private final String recipient;
    private final String subject;
    private final String content;
    private final String htmlContent;
    private final List<String> ccRecipients;
    private final List<String> bccRecipients;
    private final List<Attachment> attachments;
    private final Map<String, Object> metadata;
    private final String replyTo;

    private EmailMessage(Builder builder) {
        this.recipient = builder.recipient;
        this.subject = builder.subject;
        this.content = builder.content;
        this.htmlContent = builder.htmlContent;
        this.ccRecipients = Collections.unmodifiableList(new ArrayList<>(builder.ccRecipients));
        this.bccRecipients = Collections.unmodifiableList(new ArrayList<>(builder.bccRecipients));
        this.attachments = Collections.unmodifiableList(new ArrayList<>(builder.attachments));
        this.metadata = Collections.unmodifiableMap(new HashMap<>(builder.metadata));
        this.replyTo = builder.replyTo;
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
        return subject;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public List<String> getCcRecipients() {
        return ccRecipients;
    }

    public List<String> getBccRecipients() {
        return bccRecipients;
    }

    public List<Attachment> getAttachments() {
        return attachments;
    }

    public String getReplyTo() {
        return replyTo;
    }

    @Override
    public boolean isValid() {
        return NotificationMessage.super.isValid() &&
                subject != null && !subject.isEmpty() &&
                isValidEmail(recipient);
    }

    private boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmailMessage that = (EmailMessage) o;
        return Objects.equals(recipient, that.recipient) &&
                Objects.equals(subject, that.subject);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipient, subject);
    }

    public static class Builder {
        private String recipient;
        private String subject;
        private String content;
        private String htmlContent;
        private List<String> ccRecipients = new ArrayList<>();
        private List<String> bccRecipients = new ArrayList<>();
        private List<Attachment> attachments = new ArrayList<>();
        private Map<String, Object> metadata = new HashMap<>();
        private String replyTo;

        public Builder recipient(String recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder htmlContent(String htmlContent) {
            this.htmlContent = htmlContent;
            return this;
        }

        public Builder addCcRecipient(String ccRecipient) {
            this.ccRecipients.add(ccRecipient);
            return this;
        }

        public Builder addBccRecipient(String bccRecipient) {
            this.bccRecipients.add(bccRecipient);
            return this;
        }

        public Builder addAttachment(Attachment attachment) {
            this.attachments.add(attachment);
            return this;
        }

        public Builder metadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public Builder replyTo(String replyTo) {
            this.replyTo = replyTo;
            return this;
        }

        public EmailMessage build() {
            Objects.requireNonNull(recipient, "El destinatario es obligatorio");
            Objects.requireNonNull(subject, "El asunto es obligatorio");
            Objects.requireNonNull(content, "El contenido es obligatorio");
            return new EmailMessage(this);
        }
    }

    public record Attachment(String filename, byte[] content, String contentType) {
        public Attachment {
            Objects.requireNonNull(filename, "El nombre del archivo es obligatorio");
            Objects.requireNonNull(content, "El contenido es obligatorio");
            Objects.requireNonNull(contentType, "El tipo de contenido es obligatorio");
        }
    }
}
