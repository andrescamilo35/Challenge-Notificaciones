package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.NotificationMessage;
import com.notifications.message.PushMessage;
import com.notifications.provider.NotificationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PushChannel implements NotificationChannel {

    private static final Logger logger = LoggerFactory.getLogger(PushChannel.class);

    private final List<NotificationProvider> providers;
    private NotificationProvider activeProvider;

    public PushChannel() {
        this.providers = new ArrayList<>();
    }

    public PushChannel(NotificationProvider provider) {
        this.providers = new ArrayList<>();
        this.providers.add(provider);
        this.activeProvider = provider;
    }

    public void addProvider(NotificationProvider provider) {
        if (!"PUSH".equals(provider.getProviderType())) {
            throw new IllegalArgumentException("El proveedor debe ser de tipo PUSH");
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
        return "PUSH";
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws NotificationException {
        if (!(message instanceof PushMessage pushMessage)) {
            throw new NotificationException(
                    "El mensaje debe ser de tipo PushMessage para PushChannel",
                    "INVALID_MESSAGE_TYPE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (!pushMessage.isValid()) {
            throw new NotificationException(
                    "Mensaje push inválido: " + getValidationErrors(pushMessage),
                    "INVALID_MESSAGE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (activeProvider == null) {
            throw new NotificationException(
                    "No hay proveedor configurado para PushChannel",
                    "NO_PROVIDER",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }

        logger.info("Enviando notificación push vía proveedor: {}", activeProvider.getProviderName());

        Map<String, Object> options = new HashMap<>();
        options.put("imageUrl", pushMessage.getImageUrl());
        options.put("clickAction", pushMessage.getClickAction());
        options.put("badge", pushMessage.getBadge());
        options.put("sound", pushMessage.getSound());
        options.put("channel", pushMessage.getChannel());
        options.putAll(pushMessage.getData());

        return activeProvider.send(
                pushMessage.getRecipient(),
                pushMessage.getTitle(),
                pushMessage.getContent(),
                options
        );
    }

    private String getValidationErrors(PushMessage message) {
        List<String> errors = new ArrayList<>();
        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("El token de dispositivo es obligatorio");
        } else if (message.getRecipient().length() < 10) {
            errors.add("formato de token de dispositivo inválido (demasiado corto)");
        }
        if (message.getTitle() == null || message.getTitle().isEmpty()) {
            errors.add("el título es obligatorio");
        }
        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("el contenido es obligatorio");
        }
        return String.join(", ", errors);
    }
}
