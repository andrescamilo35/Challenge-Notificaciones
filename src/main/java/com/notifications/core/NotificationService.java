package com.notifications.core;

import com.notifications.async.RetryPolicy;
import com.notifications.channel.NotificationChannel;
import com.notifications.config.NotificationConfig;
import com.notifications.message.NotificationMessage;
import com.notifications.template.TemplateRegistry;
import com.notifications.template.TemplateMessageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationConfig config;
    private final Map<String, NotificationChannel> channels;
    private final ExecutorService executorService;
    private final NotificationEventPublisher eventPublisher;
    private Consumer<NotificationResult> onSuccessCallback;
    private BiConsumer<NotificationResult, Throwable> onErrorCallback;

    public NotificationService(NotificationConfig config) {
        this.config = config;
        this.channels = new ConcurrentHashMap<>(config.getChannels());
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        this.eventPublisher = new NotificationEventPublisher();
    }

    public NotificationService(NotificationConfig config, NotificationEventPublisher eventPublisher) {
        this.config = config;
        this.channels = new ConcurrentHashMap<>(config.getChannels());
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        this.eventPublisher = eventPublisher;
    }

    public NotificationResult send(String channelName, NotificationMessage message) {
        NotificationChannel channel = getChannelOrThrow(channelName);
        RetryPolicy retryPolicy = config.getRetryPolicy();
        int maxAttempts = retryPolicy.getMaxAttempts();

        logger.info("Enviando notificación vía canal: {}", channelName);

        NotificationException lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                NotificationResult result = channel.send(message);
                logger.info("Notificación enviada exitosamente vía canal: {}, intento: {}", channelName, attempt);

                eventPublisher.publishEvent(new NotificationEventPublisher.NotificationEvent(
                        NotificationEventPublisher.NotificationEvent.EventType.SENT,
                        result.getNotificationId(),
                        channelName,
                        result.getProvider(),
                        message.getRecipient(),
                        null,
                        attempt
                ));

                if (onSuccessCallback != null) {
                    onSuccessCallback.accept(result);
                }

                return result;
            } catch (NotificationException e) {
                lastException = e;
                logger.warn("Intento de notificación {} falló para canal: {}, error: {}",
                        attempt, channelName, e.getMessage());

                eventPublisher.publishEvent(new NotificationEventPublisher.NotificationEvent(
                        NotificationEventPublisher.NotificationEvent.EventType.RETRYING,
                        null,
                        channelName,
                        null,
                        message.getRecipient(),
                        e.getMessage(),
                        attempt
                ));

                if (attempt < maxAttempts) {
                    try {
                        long delay = retryPolicy.getDelayForAttempt(attempt);
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new NotificationException(
                                "Reintento interrumpido",
                                "RETRY_INTERRUPTED",
                                channelName,
                                NotificationException.ErrorType.NETWORK_ERROR,
                                ie
                        );
                    }
                }
            }
        }

        String errorMsg = "Falló al enviar notificación después de " + maxAttempts + " intentos: " + lastException.getMessage();

        eventPublisher.publishEvent(new NotificationEventPublisher.NotificationEvent(
                NotificationEventPublisher.NotificationEvent.EventType.FAILED,
                null,
                channelName,
                null,
                message.getRecipient(),
                errorMsg,
                maxAttempts
        ));

        if (onErrorCallback != null) {
            onErrorCallback.accept(
                    NotificationResult.failure(channelName, "UNKNOWN", lastException.getMessage(), lastException.getErrorCode()),
                    lastException
            );
        }

        throw new NotificationException(
                errorMsg,
                "MAX_RETRIES_EXCEEDED",
                channelName,
                NotificationException.ErrorType.PROVIDER_ERROR,
                lastException
        );
    }

    public NotificationResult sendTemplated(String channelName, TemplateRegistry registry,
                                            String templateName, String recipient,
                                            Map<String, Object> variables) {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);
        NotificationMessage message;

        return switch (channelName.toUpperCase()) {
            case "EMAIL" -> {
                message = factory.createEmail(templateName, recipient, variables);
                yield send(channelName, message);
            }
            case "SMS" -> {
                message = factory.createSms(templateName, recipient, variables);
                yield send(channelName, message);
            }
            case "PUSH" -> {
                message = factory.createPush(templateName, recipient, variables);
                yield send(channelName, message);
            }
            case "SLACK" -> {
                message = factory.createSlack(templateName, recipient, variables);
                yield send(channelName, message);
            }
            default -> throw new NotificationException(
                    "Canal no encontrado: " + channelName,
                    "CHANNEL_NOT_FOUND",
                    channelName,
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        };
    }

    public CompletableFuture<NotificationResult> sendAsync(String channelName, NotificationMessage message) {
        return CompletableFuture.supplyAsync(() -> send(channelName, message), executorService);
    }

    public List<CompletableFuture<NotificationResult>> sendBatch(List<NotificationRequest> requests) {
        List<CompletableFuture<NotificationResult>> futures = new ArrayList<>();
        for (NotificationRequest request : requests) {
            futures.add(sendAsync(request.channelName(), request.message()));
        }
        return futures;
    }

    public NotificationEventPublisher getEventPublisher() {
        return eventPublisher;
    }

    public NotificationService onSuccess(Consumer<NotificationResult> callback) {
        this.onSuccessCallback = callback;
        return this;
    }

    public NotificationService onError(BiConsumer<NotificationResult, Throwable> callback) {
        this.onErrorCallback = callback;
        return this;
    }

    public void shutdown() {
        executorService.shutdown();
    }

    private NotificationChannel getChannelOrThrow(String channelName) {
        if (channelName == null) {
            throw new NotificationException(
                    "El nombre del canal no puede ser nulo",
                    "INVALID_CHANNEL",
                    null,
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        NotificationChannel channel = channels.get(channelName.toUpperCase());
        if (channel == null) {
            throw new NotificationException(
                    "Canal no encontrado: " + channelName,
                    "CHANNEL_NOT_FOUND",
                    channelName,
                    NotificationException.ErrorType.CONFIGURATION_ERROR
            );
        }
        return channel;
    }

    public record NotificationRequest(String channelName, NotificationMessage message) {
    }
}
