package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProviderTest {

    @Test
    void shouldSendEmailViaSendGrid() {
        SendGridProvider provider = new SendGridProvider("api-key", "from@example.com", "Test");

        NotificationResult result = provider.send("user@example.com", "Test", "Hello", Map.of());

        assertTrue(result.isSuccess());
        assertEquals("SendGrid", provider.getProviderName());
        assertEquals("EMAIL", provider.getProviderType());
    }

    @Test
    void shouldSendEmailViaMailgun() {
        MailgunProvider provider = new MailgunProvider("api-key", "example.com", "from@example.com");

        NotificationResult result = provider.send("user@example.com", "Test", "Hello", Map.of());

        assertTrue(result.isSuccess());
        assertEquals("Mailgun", provider.getProviderName());
    }

    @Test
    void shouldSendSmsViaTwilio() {
        TwilioProvider provider = new TwilioProvider("AC123", "auth-token", "+1234567890");

        NotificationResult result = provider.send("+15551234567", null, "Hello", Map.of());

        assertTrue(result.isSuccess());
        assertEquals("Twilio", provider.getProviderName());
        assertEquals("SMS", provider.getProviderType());
    }

    @Test
    void shouldSendPushViaFCM() {
        FCMProvider provider = new FCMProvider("server-key", "project-id");

        NotificationResult result = provider.send("device-token-abc123def456", "Test", "Hello", Map.of());

        assertTrue(result.isSuccess());
        assertEquals("Firebase Cloud Messaging", provider.getProviderName());
        assertEquals("PUSH", provider.getProviderType());
    }

    @Test
    void shouldSendSlackViaWebhook() {
        SlackWebhookProvider provider = new SlackWebhookProvider("https://hooks.slack.com/test", "#general");

        NotificationResult result = provider.send(null, null, "Hello Slack", Map.of());

        assertTrue(result.isSuccess());
        assertEquals("Slack Webhook", provider.getProviderName());
        assertEquals("SLACK", provider.getProviderType());
    }

    @Test
    void shouldRejectSendGridWithInvalidEmail() {
        SendGridProvider provider = new SendGridProvider("api-key", "from@example.com", "Test");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("invalid-email", "Test", "Hello", Map.of()));

        assertEquals("INVALID_EMAIL_FORMAT", exception.getErrorCode());
    }

    @Test
    void shouldRejectTwilioWithInvalidPhone() {
        TwilioProvider provider = new TwilioProvider("AC123", "auth-token", "+1234567890");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("123456", null, "Hello", Map.of()));

        assertEquals("INVALID_PHONE_FORMAT", exception.getErrorCode());
    }

    @Test
    void shouldRejectFCMWithShortToken() {
        FCMProvider provider = new FCMProvider("server-key", "project-id");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("short", "Test", "Hello", Map.of()));

        assertEquals("INVALID_TOKEN_FORMAT", exception.getErrorCode());
    }

    @Test
    void shouldCheckSendGridConfiguration() {
        SendGridProvider configured = new SendGridProvider("api-key", "from@example.com", "Test");
        SendGridProvider unconfigured = new SendGridProvider("", "", "");

        assertTrue(configured.isConfigured());
        assertFalse(unconfigured.isConfigured());
    }

    @Test
    void shouldCheckTwilioConfiguration() {
        TwilioProvider configured = new TwilioProvider("AC123", "auth-token", "+1234567890");
        TwilioProvider unconfigured = new TwilioProvider("", "", "");

        assertTrue(configured.isConfigured());
        assertFalse(unconfigured.isConfigured());
    }

    @Test
    void shouldCheckFCMConfiguration() {
        FCMProvider configured = new FCMProvider("server-key", "project-id");
        FCMProvider unconfigured = new FCMProvider("", "");

        assertTrue(configured.isConfigured());
        assertFalse(unconfigured.isConfigured());
    }

    @Test
    void shouldCheckSlackConfiguration() {
        SlackWebhookProvider configured = new SlackWebhookProvider("https://hooks.slack.com/test", "#general");
        SlackWebhookProvider unconfigured = new SlackWebhookProvider("", "");

        assertTrue(configured.isConfigured());
        assertFalse(unconfigured.isConfigured());
    }

    @Test
    void shouldHaveDefaultTimeout() {
        SendGridProvider provider = new SendGridProvider("api-key", "from@example.com", "Test");
        assertEquals(30, provider.getTimeoutSeconds());
    }

    @Test
    void shouldRejectSendGridWithEmptyRecipient() {
        SendGridProvider provider = new SendGridProvider("api-key", "from@example.com", "Test");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("", "Test", "Hello", Map.of()));

        assertEquals("INVALID_RECIPIENT", exception.getErrorCode());
    }

    @Test
    void shouldRejectTwilioWithEmptyRecipient() {
        TwilioProvider provider = new TwilioProvider("AC123", "auth-token", "+1234567890");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("", null, "Hello", Map.of()));

        assertEquals("INVALID_RECIPIENT", exception.getErrorCode());
    }

    @Test
    void shouldRejectFCMWithEmptyRecipient() {
        FCMProvider provider = new FCMProvider("server-key", "project-id");

        NotificationException exception = assertThrows(NotificationException.class,
                () -> provider.send("", "Test", "Hello", Map.of()));

        assertEquals("INVALID_RECIPIENT", exception.getErrorCode());
    }
}
