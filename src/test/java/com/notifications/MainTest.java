package com.notifications;

import com.notifications.async.RetryPolicy;
import com.notifications.config.NotificationConfig;
import com.notifications.core.NotificationResult;
import com.notifications.core.NotificationService;
import com.notifications.message.EmailMessage;
import com.notifications.template.SimpleTemplate;
import com.notifications.template.TemplateRegistry;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void shouldVerifyFalseIsFalse() {
        assertFalse(false);
    }

    @Test
    void shouldSendEmailWithConfiguredService() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .defaultRetryAttempts(1)
                .build();

        NotificationService service = new NotificationService(config);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationResult result = service.send("EMAIL", email);

        assertTrue(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
        assertNotNull(result.getNotificationId());

        service.shutdown();
    }

    @Test
    void shouldSendTemplatedEmail() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .defaultRetryAttempts(1)
                .build();

        NotificationService service = new NotificationService(config);

        TemplateRegistry registry = TemplateRegistry.create();
        registry.register("welcome", "Welcome {{name}}!");

        NotificationResult result = service.sendTemplated("EMAIL", registry, "welcome",
                "user@example.com", Map.of("name", "John"));

        assertTrue(result.isSuccess());

        service.shutdown();
    }

    @Test
    void shouldNotifyEventListeners() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .defaultRetryAttempts(1)
                .build();

        NotificationService service = new NotificationService(config);

        final boolean[] eventReceived = {false};
        service.getEventPublisher().addListener(
                new com.notifications.core.NotificationEventPublisher.NotificationEventListener() {
                    @Override
                    public void onNotificationSent(
                            com.notifications.core.NotificationEventPublisher.NotificationEvent event) {
                        eventReceived[0] = true;
                    }

                    @Override
                    public void onNotificationFailed(
                            com.notifications.core.NotificationEventPublisher.NotificationEvent event) {
                    }

                    @Override
                    public void onNotificationRetrying(
                            com.notifications.core.NotificationEventPublisher.NotificationEvent event) {
                    }
                });

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Event Test")
                .content("Hello")
                .build();

        service.send("EMAIL", email);

        assertTrue(eventReceived[0]);

        service.shutdown();
    }

    @Test
    void shouldUseRetryPolicy() {
        RetryPolicy policy = RetryPolicy.exponentialBackoff(3, 100);

        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .retryPolicy(policy)
                .build();

        assertEquals(3, config.getDefaultRetryAttempts());
        assertEquals(100, config.getDefaultRetryDelayMillis());
        assertTrue(config.getRetryPolicy().isExponentialBackoff());
    }

    @Test
    void shouldHandleNullChannelName() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .build();

        NotificationService service = new NotificationService(config);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        assertThrows(com.notifications.core.NotificationException.class,
                () -> service.send(null, email));

        service.shutdown();
    }

    @Test
    void shouldHandleNullChannelInConfig() {
        NotificationConfig config = NotificationConfig.builder()
                .configureEmail("sg-test-key", "test@example.com", "Test App")
                .build();

        assertNull(config.getChannel(null));
    }
}
