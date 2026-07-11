package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class FCMProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(FCMProvider.class);

    private final String serverKey;
    private final String projectId;

    public FCMProvider(String serverKey, String projectId) {
        this.serverKey = serverKey;
        this.projectId = projectId;
    }

    @Override
    public String getProviderName() {
        return "Firebase Cloud Messaging";
    }

    @Override
    public String getProviderType() {
        return "PUSH";
    }

    @Override
    public NotificationResult send(String recipient, String subject, String content, Map<String, Object> options) throws NotificationException {
        logger.info("Enviando notificación push vía FCM al token de dispositivo: {}", recipient);

        try {
            // Simular llamada a la API de FCM
            // En una implementación real, esto usaría Firebase Admin SDK:
            // FirebaseMessaging.getInstance().send(message);
            // o usando la API HTTP v1:
            // HttpRequest request = HttpRequest.newBuilder()
            //     .uri(URI.create("https://fcm.googleapis.com/v1/projects/" + projectId + "/messages:send"))
            //     .header("Authorization", "Bearer " + serverKey)
            //     .POST(HttpRequest.BodyPublishers.ofString(buildFCMPayload(recipient, subject, content, options)))
            //     .build();

            validateRecipient(recipient);
            validateConfiguration();

            // Simular retardo de procesamiento
            Thread.sleep(100);

            logger.info("Notificación push enviada exitosamente vía FCM al dispositivo: {}", recipient);
            return NotificationResult.success(getChannelName(), getProviderName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NotificationException(
                    "Solicitud de FCM interrumpida",
                    "FCM_INTERRUPTED",
                    getChannelName(),
                    NotificationException.ErrorType.NETWORK_ERROR,
                    e
            );
        } catch (NotificationException e) {
            throw e;
        } catch (Exception e) {
            throw new NotificationException(
                    "Falló al enviar notificación push vía FCM: " + e.getMessage(),
                    "FCM_ERROR",
                    getChannelName(),
                    NotificationException.ErrorType.PROVIDER_ERROR,
                    e
            );
        }
    }

    @Override
    public boolean isConfigured() {
        return serverKey != null && !serverKey.isEmpty() &&
                projectId != null && !projectId.isEmpty();
    }

    private String getChannelName() {
        return "PUSH";
    }

    private void validateRecipient(String recipient) throws NotificationException {
        if (recipient == null || recipient.isEmpty()) {
            throw new NotificationException(
                    "El token de dispositivo no puede ser nulo o estar vacío",
                    "INVALID_RECIPIENT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
        // Los tokens de dispositivo de FCM típicamente tienen 152+ caracteres
        if (recipient.length() < 10) {
            throw new NotificationException(
                    "Formato de token de dispositivo inválido (demasiado corto)",
                    "INVALID_TOKEN_FORMAT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
    }

    private void validateConfiguration() throws NotificationException {
        if (serverKey == null || serverKey.isEmpty()) {
            throw new NotificationException(
                    "La clave de servidor de FCM no está configurada",
                    "MISSING_SERVER_KEY",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        if (projectId == null || projectId.isEmpty()) {
            throw new NotificationException(
                    "El ID de proyecto de FCM no está configurado",
                    "MISSING_PROJECT_ID",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
    }

    private String buildFCMPayload(String token, String title, String body, Map<String, Object> options) {
        StringBuilder payload = new StringBuilder();
        payload.append("{");
        payload.append("\"message\":{");
        payload.append("\"token\":\"").append(token).append("\",");
        payload.append("\"notification\":{");
        payload.append("\"title\":\"").append(title).append("\",");
        payload.append("\"body\":\"").append(body).append("\"");
        payload.append("}");
        if (options != null && !options.isEmpty()) {
            payload.append(",\"data\":{");
            options.forEach((key, value) -> payload.append("\"").append(key).append("\":\"").append(value).append("\","));
            payload.setLength(payload.length() - 1); // Eliminar coma final
            payload.append("}");
        }
        payload.append("}}}");
        return payload.toString();
    }
}
