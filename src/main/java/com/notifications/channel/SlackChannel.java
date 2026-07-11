package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.NotificationMessage;
import com.notifications.message.SlackMessage;
import com.notifications.provider.NotificationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SlackChannel implements NotificationChannel {

    private static final Logger logger = LoggerFactory.getLogger(SlackChannel.class);

    private final List<NotificationProvider> providers;
    private NotificationProvider activeProvider;

    public SlackChannel() {
        this.providers = new ArrayList<>();
    }

    public SlackChannel(NotificationProvider provider) {
        this.providers = new ArrayList<>();
        this.providers.add(provider);
        this.activeProvider = provider;
    }

    public void addProvider(NotificationProvider provider) {
        if (!"SLACK".equals(provider.getProviderType())) {
            throw new IllegalArgumentException("El proveedor debe ser de tipo SLACK");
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
        return "SLACK";
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws NotificationException {
        if (!(message instanceof SlackMessage slackMessage)) {
            throw new NotificationException(
                    "El mensaje debe ser de tipo SlackMessage para SlackChannel",
                    "INVALID_MESSAGE_TYPE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (!slackMessage.isValid()) {
            throw new NotificationException(
                    "Mensaje de Slack inválido: " + getValidationErrors(slackMessage),
                    "INVALID_MESSAGE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (activeProvider == null) {
            throw new NotificationException(
                    "No hay proveedor configurado para SlackChannel",
                    "NO_PROVIDER",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }

        logger.info("Enviando notificación de Slack vía proveedor: {}", activeProvider.getProviderName());

        Map<String, Object> options = new HashMap<>();
        options.put("username", slackMessage.getUsername());
        options.put("icon_emoji", slackMessage.getIconEmoji());
        options.put("attachments", slackMessage.getAttachments());
        options.put("blocks", slackMessage.getBlocks());

        return activeProvider.send(
                slackMessage.getRecipient(),
                null,
                slackMessage.getContent(),
                options
        );
    }

    private String getValidationErrors(SlackMessage message) {
        List<String> errors = new ArrayList<>();
        if (message.getChannel() == null || message.getChannel().isEmpty()) {
            errors.add("el canal es obligatorio");
        }
        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("el contenido es obligatorio");
        }
        return String.join(", ", errors);
    }
}
