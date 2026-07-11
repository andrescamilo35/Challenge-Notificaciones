package com.notifications.core;

import com.notifications.channel.EmailChannel;
import com.notifications.config.NotificationConfig;
import com.notifications.message.EmailMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.PushMessage;
import com.notifications.provider.SendGridProvider;
import com.notifications.provider.TwilioProvider;
import com.notifications.provider.FCMProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    private NotificationConfig config;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        config = NotificationConfig.builder()
                .configureEmail("sg-api-key-12345", "test@example.com", "Test App")
                .configureSms("AC1234567890", "auth-token", "+1234567890")
                .configurePush("fcm-server-key", "test-project-id")
                .defaultRetryAttempts(1)
                .build();

        service = new NotificationService(config);
    }

    @Test
    void shouldSendEmailNotification() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test Email")
                .content("Hello World")
                .build();

        NotificationResult result = service.send("EMAIL", email);

        assertTrue(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
        assertEquals("SendGrid", result.getProvider());
    }

    @Test
    void shouldSendSmsNotification() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Your OTP is 123456")
                .build();

        NotificationResult result = service.send("SMS", sms);

        assertTrue(result.isSuccess());
        assertEquals("SMS", result.getChannel());
        assertEquals("Twilio", result.getProvider());
    }

    @Test
    void shouldSendPushNotification() {
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("New Message")
                .content("You have a new message")
                .build();

        NotificationResult result = service.send("PUSH", push);

        assertTrue(result.isSuccess());
        assertEquals("PUSH", result.getChannel());
        assertEquals("Firebase Cloud Messaging", result.getProvider());
    }

    @Test
    void shouldThrowExceptionForInvalidChannel() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> service.send("WHATSAPP", email));

        assertEquals("CHANNEL_NOT_FOUND", exception.getErrorCode());
        assertEquals("WHATSAPP", exception.getChannel());
    }

    @Test
    void shouldThrowExceptionForInvalidEmail() {
        EmailMessage invalidEmail = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> service.send("EMAIL", invalidEmail));

        assertEquals("MAX_RETRIES_EXCEEDED", exception.getErrorCode());
        assertEquals("EMAIL", exception.getChannel());
    }

    @Test
    void shouldSendAsyncNotification() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Async Test")
                .content("Hello")
                .build();

        var future = service.sendAsync("EMAIL", email);

        assertNotNull(future);
        NotificationResult result = future.join();
        assertTrue(result.isSuccess());

        service.shutdown();
    }

    @Test
    void shouldSendBatchNotifications() {
        var requests = java.util.List.of(
                new NotificationService.NotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user1@example.com")
                                .subject("Batch 1")
                                .content("Message 1")
                                .build()),
                new NotificationService.NotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user2@example.com")
                                .subject("Batch 2")
                                .content("Message 2")
                                .build())
        );

        var futures = service.sendBatch(requests);

        assertEquals(2, futures.size());

        java.util.concurrent.CompletableFuture.allOf(futures.toArray(new java.util.concurrent.CompletableFuture[0])).join();

        service.shutdown();
    }

    @Test
    void shouldHandleSuccessCallback() {
        final boolean[] callbackCalled = {false};

        service.onSuccess(result -> callbackCalled[0] = true);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Callback Test")
                .content("Hello")
                .build();

        service.send("EMAIL", email);

        assertTrue(callbackCalled[0]);
    }

    @Test
    void shouldBuildNotificationResult() {
        NotificationResult result = NotificationResult.builder()
                .success(true)
                .channel("EMAIL")
                .provider("SendGrid")
                .build();

        assertTrue(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
        assertEquals("SendGrid", result.getProvider());
        assertNotNull(result.getNotificationId());
        assertNotNull(result.getTimestamp());
    }

    @Test
    void shouldBuildNotificationConfig() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("api-key", "from@example.com", "Test")
                .configureSms("account-sid", "auth-token", "+1234567890")
                .enableAsync(false)
                .defaultRetryAttempts(5)
                .defaultRetryDelayMillis(2000)
                .build();

        assertNotNull(config.getChannel("EMAIL"));
        assertNotNull(config.getChannel("SMS"));
        assertFalse(config.isAsyncEnabled());
        assertEquals(5, config.getDefaultRetryAttempts());
        assertEquals(2000, config.getDefaultRetryDelayMillis());
    }
}
