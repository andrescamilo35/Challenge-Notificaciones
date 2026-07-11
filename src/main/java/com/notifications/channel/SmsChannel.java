package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.NotificationMessage;
import com.notifications.message.SmsMessage;
import com.notifications.provider.NotificationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SmsChannel implements NotificationChannel {

    private static final Logger logger = LoggerFactory.getLogger(SmsChannel.class);

    private final List<NotificationProvider> providers;
    private NotificationProvider activeProvider;

    public SmsChannel() {
        this.providers = new ArrayList<>();
    }

    public SmsChannel(NotificationProvider provider) {
        this.providers = new ArrayList<>();
        this.providers.add(provider);
        this.activeProvider = provider;
    }

    public void addProvider(NotificationProvider provider) {
        if (!"SMS".equals(provider.getProviderType())) {
            throw new IllegalArgumentException("El proveedor debe ser de tipo SMS");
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
        return "SMS";
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws NotificationException {
        if (!(message instanceof SmsMessage smsMessage)) {
            throw new NotificationException(
                    "El mensaje debe ser de tipo SmsMessage para SmsChannel",
                    "INVALID_MESSAGE_TYPE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (!smsMessage.isValid()) {
            throw new NotificationException(
                    "Mensaje SMS inválido: " + getValidationErrors(smsMessage),
                    "INVALID_MESSAGE",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }

        if (activeProvider == null) {
            throw new NotificationException(
                    "No hay proveedor configurado para SmsChannel",
                    "NO_PROVIDER",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }

        logger.info("Enviando notificación SMS vía proveedor: {}", activeProvider.getProviderName());

        Map<String, Object> options = new HashMap<>();
        options.put("senderId", smsMessage.getSenderId());

        return activeProvider.send(
                smsMessage.getRecipient(),
                null,
                smsMessage.getContent(),
                options
        );
    }

    private String getValidationErrors(SmsMessage message) {
        List<String> errors = new ArrayList<>();
        if (message.getRecipient() == null || message.getRecipient().isEmpty()) {
            errors.add("El número de teléfono del destinatario es obligatorio");
        } else if (!message.getRecipient().matches("^\\+[1-9]\\d{1,14}$")) {
            errors.add("formato de número de teléfono inválido (debe ser E.164)");
        }
        if (message.getContent() == null || message.getContent().isEmpty()) {
            errors.add("el contenido es obligatorio");
        } else if (message.getContent().length() > 1600) {
            errors.add("el contenido excede los 1600 caracteres");
        }
        return String.join(", ", errors);
    }
}
