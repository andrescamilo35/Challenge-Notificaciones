package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class MailgunProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(MailgunProvider.class);

    private final String apiKey;
    private final String domain;
    private final String fromEmail;

    public MailgunProvider(String apiKey, String domain, String fromEmail) {
        this.apiKey = apiKey;
        this.domain = domain;
        this.fromEmail = fromEmail;
    }

    @Override
    public String getProviderName() {
        return "Mailgun";
    }

    @Override
    public String getProviderType() {
        return "EMAIL";
    }

    @Override
    public NotificationResult send(String recipient, String subject, String content, Map<String, Object> options) throws NotificationException {
        logger.info("Enviando email vía Mailgun a: {}, asunto: {}", recipient, subject);

        try {
            // Simular llamada a la API de Mailgun
            // En una implementación real, esto usaría la API HTTP de Mailgun:
            // HttpClient client = HttpClient.newHttpClient();
            // HttpRequest request = HttpRequest.newBuilder()
            //     .uri(URI.create("https://api.mailgun.net/v3/" + domain + "/messages"))
            //     .header("Authorization", "Basic " + Base64.getEncoder().encodeToString(("api:" + apiKey).getBytes()))
            //     .POST(buildFormData(recipient, subject, content))
            //     .build();
            // HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            validateRecipient(recipient);
            validateConfiguration();

            // Simular retardo de procesamiento
            Thread.sleep(100);

            logger.info("Email enviado exitosamente vía Mailgun a: {}", recipient);
            return NotificationResult.success(getChannelName(), getProviderName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NotificationException(
                    "Solicitud de Mailgun interrumpida",
                    "MAILGUN_INTERRUPTED",
                    getChannelName(),
                    NotificationException.ErrorType.NETWORK_ERROR,
                    e
            );
        } catch (NotificationException e) {
            throw e;
        } catch (Exception e) {
            throw new NotificationException(
                    "Falló al enviar email vía Mailgun: " + e.getMessage(),
                    "MAILGUN_ERROR",
                    getChannelName(),
                    NotificationException.ErrorType.PROVIDER_ERROR,
                    e
            );
        }
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() &&
                domain != null && !domain.isEmpty() &&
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

    private void validateConfiguration() throws NotificationException {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new NotificationException(
                    "La API key de Mailgun no está configurada",
                    "MISSING_API_KEY",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        if (domain == null || domain.isEmpty()) {
            throw new NotificationException(
                    "El dominio de Mailgun no está configurado",
                    "MISSING_DOMAIN",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
    }
}
