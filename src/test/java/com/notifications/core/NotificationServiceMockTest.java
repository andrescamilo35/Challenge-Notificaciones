package com.notifications.core;

import com.notifications.channel.NotificationChannel;
import com.notifications.config.NotificationConfig;
import com.notifications.message.EmailMessage;
import com.notifications.message.NotificationMessage;
import com.notifications.provider.NotificationProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceMockTest {

    @Mock
    private NotificationChannel mockChannel;

    @Mock
    private NotificationProvider mockProvider;

    private NotificationConfig config;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        when(mockChannel.getChannelName()).thenReturn("EMAIL");
        config = NotificationConfig.builder()
                .addChannel(mockChannel)
                .defaultRetryAttempts(1)
                .build();
        service = new NotificationService(config);
    }

    @Test
    void shouldSendViaMockChannel() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationResult expectedResult = NotificationResult.success("EMAIL", "MockProvider");
        when(mockChannel.send(any())).thenReturn(expectedResult);

        NotificationResult result = service.send("EMAIL", email);

        assertTrue(result.isSuccess());
        verify(mockChannel, times(1)).send(email);
    }

    @Test
    void shouldRetryOnFailure() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        config = NotificationConfig.builder()
                .addChannel(mockChannel)
                .defaultRetryAttempts(3)
                .defaultRetryDelayMillis(10)
                .build();
        service = new NotificationService(config);

        NotificationResult successResult = NotificationResult.success("EMAIL", "Mock");

        when(mockChannel.send(any()))
                .thenThrow(new NotificationException("Temporary error", "TEMP_ERROR", "EMAIL",
                        NotificationException.ErrorType.PROVIDER_ERROR))
                .thenReturn(successResult);

        NotificationResult result = service.send("EMAIL", email);

        assertTrue(result.isSuccess());
        verify(mockChannel, times(2)).send(email);
    }

    @Test
    void shouldThrowAfterMaxRetries() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        config = NotificationConfig.builder()
                .addChannel(mockChannel)
                .defaultRetryAttempts(2)
                .defaultRetryDelayMillis(10)
                .build();
        service = new NotificationService(config);

        NotificationException expectedException = new NotificationException(
                "Provider error", "PROVIDER_ERROR", "EMAIL",
                NotificationException.ErrorType.PROVIDER_ERROR);
        when(mockChannel.send(any())).thenThrow(expectedException);

        NotificationException exception = assertThrows(NotificationException.class,
                () -> service.send("EMAIL", email));

        assertEquals("MAX_RETRIES_EXCEEDED", exception.getErrorCode());
        verify(mockChannel, times(2)).send(email);
    }

    @Test
    void shouldCallSuccessCallback() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        final boolean[] callbackCalled = {false};
        service.onSuccess(result -> callbackCalled[0] = true);

        when(mockChannel.send(any())).thenReturn(NotificationResult.success("EMAIL", "Mock"));

        service.send("EMAIL", email);

        assertTrue(callbackCalled[0]);
    }

    @Test
    void shouldCallErrorCallback() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        config = NotificationConfig.builder()
                .addChannel(mockChannel)
                .defaultRetryAttempts(1)
                .defaultRetryDelayMillis(10)
                .build();
        service = new NotificationService(config);

        final boolean[] errorCalled = {false};
        service.onError((result, error) -> errorCalled[0] = true);

        when(mockChannel.send(any())).thenThrow(new NotificationException(
                "Error", "ERR", "EMAIL", NotificationException.ErrorType.PROVIDER_ERROR));

        try {
            service.send("EMAIL", email);
        } catch (NotificationException e) {
            // Esperado
        }

        assertTrue(errorCalled[0]);
    }

    @Test
    void shouldThrowForUnknownChannel() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> service.send("UNKNOWN", email));

        assertEquals("CHANNEL_NOT_FOUND", exception.getErrorCode());
    }

    @Test
    void shouldSendAsyncViaMockChannel() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        when(mockChannel.send(any())).thenReturn(NotificationResult.success("EMAIL", "Mock"));

        var future = service.sendAsync("EMAIL", email);

        assertNotNull(future);
        NotificationResult result = future.join();
        assertTrue(result.isSuccess());

        service.shutdown();
    }

    @Test
    void shouldNotRetryWhenSuccessOnFirstAttempt() throws NotificationException {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        config = NotificationConfig.builder()
                .addChannel(mockChannel)
                .defaultRetryAttempts(5)
                .defaultRetryDelayMillis(10)
                .build();
        service = new NotificationService(config);

        when(mockChannel.send(any())).thenReturn(NotificationResult.success("EMAIL", "Mock"));

        service.send("EMAIL", email);

        verify(mockChannel, times(1)).send(email);
    }

    @Test
    void shouldGetChannelFromConfig() {
        NotificationChannel channel = config.getChannel("EMAIL");

        assertNotNull(channel);
        assertEquals(mockChannel, channel);
    }

    @Test
    void shouldReturnNullForMissingChannel() {
        NotificationChannel channel = config.getChannel("WHATSAPP");

        assertNull(channel);
    }

    @Test
    void shouldBuildConfigWithBuilder() {
        NotificationConfig cfg = NotificationConfig.builder()
                .addChannel(mockChannel)
                .enableAsync(false)
                .defaultRetryAttempts(5)
                .defaultRetryDelayMillis(2000)
                .build();

        assertFalse(cfg.isAsyncEnabled());
        assertEquals(5, cfg.getDefaultRetryAttempts());
        assertEquals(2000, cfg.getDefaultRetryDelayMillis());
        assertEquals(1, cfg.getChannels().size());
    }

    @Test
    void shouldBuildNotificationResultWithBuilder() {
        NotificationResult result = NotificationResult.builder()
                .notificationId("test-id")
                .success(true)
                .channel("EMAIL")
                .provider("SendGrid")
                .errorMessage("test error")
                .errorCode("TEST_ERR")
                .attemptCount(3)
                .build();

        assertEquals("test-id", result.getNotificationId());
        assertTrue(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
        assertEquals("SendGrid", result.getProvider());
        assertEquals("test error", result.getErrorMessage());
        assertEquals("TEST_ERR", result.getErrorCode());
        assertEquals(3, result.getAttemptCount());
    }

    @Test
    void shouldBuildFailureResult() {
        NotificationResult result = NotificationResult.failure("EMAIL", "SendGrid", "Error", "ERR");

        assertFalse(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
        assertEquals("Error", result.getErrorMessage());
    }

    @Test
    void shouldHaveDefaultResultValues() {
        NotificationResult result = NotificationResult.success("EMAIL", "SendGrid");

        assertNotNull(result.getNotificationId());
        assertNotNull(result.getTimestamp());
        assertEquals(1, result.getAttemptCount());
        assertNull(result.getErrorMessage());
        assertNull(result.getErrorCode());
    }
}
