package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class SendGridProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(SendGridProvider.class);

    private final String apiKey;
    private final String fromEmail;
    private final String fromName;

    public SendGridProvider(String apiKey, String fromEmail, String fromName) {
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.fromName = fromName;
    }

    @Override
    public String getProviderName() {
        return "SendGrid";
    }

    @Override
    public String getProviderType() {
        return "EMAIL";
    }

    @Override
    public NotificationResult send(String recipient, String subject, String content, Map<String, Object> options) throws NotificationException {
        logger.info("Enviando email vía SendGrid a: {}, asunto: {}", recipient, subject);

        try {
            // Simular llamada a la API de SendGrid
            // En una implementación real, esto usaría el SDK Java de SendGrid:
            // SendGrid sg = new SendGrid(apiKey);
            // Request request = new Request();
            // request.setMethod(Method.POST);
            // request.setEndpoint("mail/send");
            // request.setBody(buildMailBody(recipient, subject, content));
            // Response response = sg.api(request);

            validateRecipient(recipient);
            validateApiKey();

            // Simular retardo de procesamiento
            Thread.sleep(100);

            logger.info("Email enviado exitosamente vía SendGrid a: {}", recipient);
            return NotificationResult.success(getChannelName(), getProviderName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NotificationException(
                    "Solicitud de SendGrid interrumpida",
                    "SENDGRID_INTERRUPTED",
                    getChannelName(),
                    NotificationException.ErrorType.NETWORK_ERROR,
                    e
            );
        } catch (NotificationException e) {
            throw e;
        } catch (Exception e) {
            throw new NotificationException(
                    "Falló al enviar email vía SendGrid: " + e.getMessage(),
                    "SENDGRID_ERROR",
                    getChannelName(),
                    NotificationException.ErrorType.PROVIDER_ERROR,
                    e
            );
        }
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() &&
                fromEmail != null && !fromEmail.isEmpty();
    }

    private String getChannelName() {
        return "EMAIL";
    }

    private void validateRecipient(String recipient) throws NotificationException {
        if (recipient == null || recipient.isEmpty()) {
            throw new NotificationException(
                    "El email del destinatario no puede ser nulo o estar vacío",
                    "INVALID_RECIPIENT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
        if (!recipient.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new NotificationException(
                    "Formato de email inválido: " + recipient,
                    "INVALID_EMAIL_FORMAT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
    }

    private void validateApiKey() throws NotificationException {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new NotificationException(
                    "La API key de SendGrid no está configurada",
                    "MISSING_API_KEY",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
    }

    private String buildMailBody(String recipient, String subject, String content) {
        return """
                {
                    "personalizations": [{"to": [{"email": "%s"}]}],
                    "from": {"email": "%s", "name": "%s"},
                    "subject": "%s",
                    "content": [{"type": "text/plain", "value": "%s"}]
                }
                """.formatted(recipient, fromEmail, fromName, subject, content);
    }
}
