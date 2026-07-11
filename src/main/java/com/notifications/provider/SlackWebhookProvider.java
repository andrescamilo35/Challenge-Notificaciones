package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class SlackWebhookProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(SlackWebhookProvider.class);

    private final String webhookUrl;
    private final String channel;

    public SlackWebhookProvider(String webhookUrl, String channel) {
        this.webhookUrl = webhookUrl;
        this.channel = channel;
    }

    @Override
    public String getProviderName() {
        return "Slack Webhook";
    }

    @Override
    public String getProviderType() {
        return "SLACK";
    }

    @Override
    public NotificationResult send(String recipient, String subject, String content, Map<String, Object> options) throws NotificationException {
        logger.info("Enviando mensaje de Slack vía webhook al canal: {}", channel);

        try {
            // Simular llamada a la API de Slack Webhook
            // En una implementación real, esto usaría los Webhooks de Entrada de Slack:
            // HttpClient client = HttpClient.newHttpClient();
            // HttpRequest request = HttpRequest.newBuilder()
            //     .uri(URI.create(webhookUrl))
            //     .header("Content-Type", "application/json")
            //     .POST(HttpRequest.BodyPublishers.ofString(buildSlackPayload(content, options)))
            //     .build();
            // HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            validateConfiguration();

            // Simular retardo de procesamiento
            Thread.sleep(100);

            logger.info("Mensaje de Slack enviado exitosamente vía webhook al canal: {}", channel);
            return NotificationResult.success(getChannelName(), getProviderName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NotificationException(
                    "Solicitud de webhook de Slack interrumpida",
                    "SLACK_INTERRUPTED",
                    getChannelName(),
                    NotificationException.ErrorType.NETWORK_ERROR,
                    e
            );
        } catch (Exception e) {
            throw new NotificationException(
                    "Falló al enviar mensaje de Slack vía webhook: " + e.getMessage(),
                    "SLACK_WEBHOOK_ERROR",
                    getChannelName(),
                    NotificationException.ErrorType.PROVIDER_ERROR,
                    e
            );
        }
    }

    @Override
    public boolean isConfigured() {
        return webhookUrl != null && !webhookUrl.isEmpty() &&
                channel != null && !channel.isEmpty();
    }

    private String getChannelName() {
        return "SLACK";
    }

    private void validateConfiguration() throws NotificationException {
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            throw new NotificationException(
                    "La URL del webhook de Slack no está configurada",
                    "MISSING_WEBHOOK_URL",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        if (channel == null || channel.isEmpty()) {
            throw new NotificationException(
                    "El canal de Slack no está configurado",
                    "MISSING_CHANNEL",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
    }

    private String buildSlackPayload(String text, Map<String, Object> options) {
        StringBuilder payload = new StringBuilder();
        payload.append("{");
        payload.append("\"channel\":\"").append(channel).append("\",");
        payload.append("\"text\":\"").append(text).append("\"");
        if (options != null && options.containsKey("username")) {
            payload.append(",\"username\":\"").append(options.get("username")).append("\"");
        }
        if (options != null && options.containsKey("icon_emoji")) {
            payload.append(",\"icon_emoji\":\"").append(options.get("icon_emoji")).append("\"");
        }
        payload.append("}");
        return payload.toString();
    }
}
