package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.EmailMessage;
import com.notifications.message.NotificationMessage;
import com.notifications.provider.NotificationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmailChannel implements NotificationChannel {

    private static final Logger logger = LoggerFactory.getLogger(EmailChannel.class);

    private final List<NotificationProvider> providers;
    private NotificationProvider activeProvider;

    public EmailChannel() {
        this.providers = new ArrayList<>();
    }

    public EmailChannel(NotificationProvider provider) {
        this.providers = new ArrayList<>();
        this.providers.add(provider);
        this.activeProvider = provider;
    }

    public void addProvider(NotificationProvider provider) {
        if (!"EMAIL".equals(provider.getProviderType())) {
            throw new IllegalArgumentException("El proveedor debe ser de tipo EMAIL");
        }
        providers.add(provider);
        if (activeProvider == null) {
            activeProvider = provider;
        }
    }

    public void setActiveProvider(NotificationProvider provider) {
        if (!providers.contains(provider)) {
            throw new IllegalArgumentException("El proveedor debe agregarse primero");
        }
        this.activeProvider = provider;
    }

    public List<NotificationProvider> getProviders() {
        return List.copyOf(providers);
    }

    @Override
    public String getChannelName() {
        return "EMAIL";
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws NotificationException {
        if (!(message instanceof EmailMessage emailMessage)) {
            throw new NotificationException(
                    "El mensaje debe ser de tipo EmailMessage para EmailChannel",
                    "INVALID_MESSAGE_TYPE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (!emailMessage.isValid()) {
            throw new NotificationException(
                    "Mensaje de email inválido: " + getValidationErrors(emailMessage),
                    "INVALID_MESSAGE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (activeProvider == null) {
            throw new NotificationException(
                    "No hay proveedor configurado para EmailChannel",
                    "NO_PROVIDER",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }

        logger.info("Enviando notificación de email vía proveedor: {}", activeProvider.getProviderName());

        Map<String, Object> options = new HashMap<>();
        options.put("cc", emailMessage.getCcRecipients());
        options.put("bcc", emailMessage.getBccRecipients());
        options.put("replyTo", emailMessage.getReplyTo());
        options.put("htmlContent", emailMessage.getHtmlContent());
        options.put("attachments", emailMessage.getAttachments());

        return activeProvider.send(
                emailMessage.getRecipient(),
                emailMessage.getSubject(),
                emailMessage.getContent(),
                options
        );
    }

    private String getValidationErrors(EmailMessage message) {
        List<String> errors = new ArrayList<>();
        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("El destinatario es obligatorio");
        } else if (!message.getRecipient().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errors.add("formato de email inválido");
        }
        if (message.getSubject() == null || message.getSubject().isEmpty()) {
            errors.add("el asunto es obligatorio");
        }
        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("el contenido es obligatorio");
        }
        return String.join(", ", errors);
    }
}
