package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class TwilioProvider implements NotificationProvider {

    private static final Logger logger = LoggerFactory.getLogger(TwilioProvider.class);

    private final String accountSid;
    private final String authToken;
    private final String fromPhoneNumber;

    public TwilioProvider(String accountSid, String authToken, String fromPhoneNumber) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromPhoneNumber = fromPhoneNumber;
    }

    @Override
    public String getProviderName() {
        return "Twilio";
    }

    @Override
    public String getProviderType() {
        return "SMS";
    }

    @Override
    public NotificationResult send(String recipient, String subject, String content, Map<String, Object> options) throws NotificationException {
        logger.info("Enviando SMS vía Twilio a: {}", recipient);

        try {
            // Simular llamada a la API de Twilio
            // En una implementación real, esto usaría el SDK Java de Twilio:
            // Twilio.init(accountSid, authToken);
            // Message message = Message.creator(
            //         new PhoneNumber(recipient),
            //         new PhoneNumber(fromPhoneNumber),
            //         content
            //     ).create();

            validateRecipient(recipient);
            validateConfiguration();

            // Simular retardo de procesamiento
            Thread.sleep(100);

            logger.info("SMS enviado exitosamente vía Twilio a: {}", recipient);
            return NotificationResult.success(getChannelName(), getProviderName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NotificationException(
                    "Solicitud de Twilio interrumpida",
                    "TWILIO_INTERRUPTED",
                    getChannelName(),
                    NotificationException.ErrorType.NETWORK_ERROR,
                    e
            );
        } catch (NotificationException e) {
            throw e;
        } catch (Exception e) {
            throw new NotificationException(
                    "Falló al enviar SMS vía Twilio: " + e.getMessage(),
                    "TWILIO_ERROR",
                    getChannelName(),
                    NotificationException.ErrorType.PROVIDER_ERROR,
                    e
            );
        }
    }

    @Override
    public boolean isConfigured() {
        return accountSid != null && !accountSid.isEmpty() &&
                authToken != null && !authToken.isEmpty() &&
                fromPhoneNumber != null && !fromPhoneNumber.isEmpty();
    }

    private String getChannelName() {
        return "SMS";
    }

    private void validateRecipient(String recipient) throws NotificationException {
        if (recipient == null || recipient.isEmpty()) {
            throw new NotificationException(
                    "El número de teléfono del destinatario no puede ser nulo o estar vacío",
                    "INVALID_RECIPIENT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
        if (!recipient.matches("^\\+[1-9]\\d{1,14}$")) {
            throw new NotificationException(
                    "Formato de número de teléfono inválido (debe ser E.164): " + recipient,
                    "INVALID_PHONE_FORMAT",
                    getChannelName(),
                    NotificationException.ErrorType.VALIDATION_ERROR
            );
        }
    }

    private void validateConfiguration() throws NotificationException {
        if (accountSid == null || accountSid.isEmpty()) {
            throw new NotificationException(
                    "El Account SID de Twilio no está configurado",
                    "MISSING_ACCOUNT_SID",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        if (authToken == null || authToken.isEmpty()) {
            throw new NotificationException(
                    "El Auth Token de Twilio no está configurado",
                    "MISSING_AUTH_TOKEN",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        if (fromPhoneNumber == null || fromPhoneNumber.isEmpty()) {
            throw new NotificationException(
                    "El número de teléfono de origen de Twilio no está configurado",
                    "MISSING_FROM_PHONE",
                    getChannelName(),
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
    }
}
