package com.notifications.async;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.EmailMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AsyncTest {

    private AsyncNotificationSender sender;

    @BeforeEach
    void setUp() {
        sender = new AsyncNotificationSender();
    }

    @AfterEach
    void tearDown() {
        sender.shutdown();
    }

    @Test
    void shouldSendAsyncNotification() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        CompletableFuture<NotificationResult> future = sender.sendAsync(
                "EMAIL",
                email,
                (channel, message) -> NotificationResult.success(channel, "MockProvider")
        );

        assertNotNull(future);
        NotificationResult result = future.join();
        assertTrue(result.isSuccess());
    }

    @Test
    void shouldCallSuccessCallback() {
        AtomicBoolean callbackCalled = new AtomicBoolean(false);

        sender.onSuccess(result -> callbackCalled.set(true));

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        sender.sendAsync(
                "EMAIL",
                email,
                (channel, message) -> NotificationResult.success(channel, "MockProvider")
        ).join();

        assertTrue(callbackCalled.get());
    }

    @Test
    void shouldCallErrorCallback() {
        AtomicBoolean errorCallbackCalled = new AtomicBoolean(false);

        sender.onError(error -> errorCallbackCalled.set(true));

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        try {
            sender.sendAsync(
                    "EMAIL",
                    email,
                    (channel, message) -> {
                        throw new NotificationException(
                                "Mock error",
                                "MOCK_ERROR",
                                channel,
                                NotificationException.ErrorType.PROVIDER_ERROR
                        );
                    }
            ).join();
        } catch (Exception e) {
            // Esperado
        }

        assertTrue(errorCallbackCalled.get());
    }

    @Test
    void shouldSendBatchAsync() {
        List<AsyncNotificationSender.BatchNotificationRequest> requests = List.of(
                new AsyncNotificationSender.BatchNotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user1@example.com")
                                .subject("Test 1")
                                .content("Hello 1")
                                .build()),
                new AsyncNotificationSender.BatchNotificationRequest("EMAIL",
                        EmailMessage.builder()
                                .recipient("user2@example.com")
                                .subject("Test 2")
                                .content("Hello 2")
                                .build())
        );

        List<CompletableFuture<NotificationResult>> futures = sender.sendBatchAsync(
                requests,
                (channel, message) -> NotificationResult.success(channel, "MockProvider")
        );

        assertEquals(2, futures.size());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        futures.forEach(future -> assertTrue(future.join().isSuccess()));
    }

    @Test
    void shouldExecuteOnVirtualThreads() {
        AtomicBoolean executedOnDifferentThread = new AtomicBoolean(false);
        String originalThreadName = Thread.currentThread().getName();

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        sender.sendAsync(
                "EMAIL",
                email,
                (channel, message) -> {
                    String currentThreadName = Thread.currentThread().getName();
                    if (!currentThreadName.equals(originalThreadName)) {
                        executedOnDifferentThread.set(true);
                    }
                    return NotificationResult.success(channel, "MockProvider");
                }
        ).join();

        assertTrue(executedOnDifferentThread.get());
    }

    @Test
    void shouldBuildRetryPolicy() {
        RetryPolicy policy = RetryPolicy.builder()
                .maxAttempts(5)
                .initialDelayMillis(500)
                .maxDelayMillis(10000)
                .backoffMultiplier(3.0)
                .exponentialBackoff(true)
                .build();

        assertEquals(5, policy.getMaxAttempts());
        assertEquals(500, policy.getInitialDelayMillis());
        assertEquals(10000, policy.getMaxDelayMillis());
        assertEquals(3.0, policy.getBackoffMultiplier());
        assertTrue(policy.isExponentialBackoff());
    }

    @Test
    void shouldCalculateExponentialBackoff() {
        RetryPolicy policy = RetryPolicy.exponentialBackoff(5, 1000);

        assertEquals(1000, policy.getDelayForAttempt(1));
        assertEquals(2000, policy.getDelayForAttempt(2));
        assertEquals(4000, policy.getDelayForAttempt(3));
        assertEquals(8000, policy.getDelayForAttempt(4));
        assertEquals(16000, policy.getDelayForAttempt(5));
    }

    @Test
    void shouldCalculateFixedDelay() {
        RetryPolicy policy = RetryPolicy.fixedDelay(3, 500);

        assertEquals(500, policy.getDelayForAttempt(1));
        assertEquals(500, policy.getDelayForAttempt(2));
        assertEquals(500, policy.getDelayForAttempt(3));
    }

    @Test
    void shouldHaveDefaultRetryPolicy() {
        RetryPolicy policy = RetryPolicy.defaultPolicy();

        assertEquals(3, policy.getMaxAttempts());
        assertEquals(1000, policy.getInitialDelayMillis());
        assertTrue(policy.isExponentialBackoff());
    }

    @Test
    void shouldHaveNoRetryPolicy() {
        RetryPolicy policy = RetryPolicy.noRetry();

        assertEquals(1, policy.getMaxAttempts());
    }
}
