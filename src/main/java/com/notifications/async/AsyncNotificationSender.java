package com.notifications.async;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class AsyncNotificationSender {

    private static final Logger logger = LoggerFactory.getLogger(AsyncNotificationSender.class);

    private final ExecutorService executorService;
    private Consumer<NotificationResult> onSuccessCallback;
    private Consumer<NotificationException> onErrorCallback;

    public AsyncNotificationSender() {
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
    }

    public AsyncNotificationSender(ExecutorService executorService) {
        this.executorService = executorService;
    }

    public CompletableFuture<NotificationResult> sendAsync(
            String channelName,
            NotificationMessage message,
            NotificationSender sender) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.debug("Iniciando envío asíncrono para canal: {}", channelName);
                NotificationResult result = sender.send(channelName, message);

                if (onSuccessCallback != null) {
                    onSuccessCallback.accept(result);
                }

                return result;
            } catch (NotificationException e) {
                logger.error("Envío asíncrono falló para canal: {}, error: {}", channelName, e.getMessage());

                if (onErrorCallback != null) {
                    onErrorCallback.accept(e);
                }

                throw e;
            }
        }, executorService);
    }

    public List<CompletableFuture<NotificationResult>> sendBatchAsync(
            List<BatchNotificationRequest> requests,
            NotificationSender sender) {

        List<CompletableFuture<NotificationResult>> futures = new ArrayList<>();
        for (BatchNotificationRequest request : requests) {
            futures.add(sendAsync(request.channelName(), request.message(), sender));
        }
        return futures;
    }

    public AsyncNotificationSender onSuccess(Consumer<NotificationResult> callback) {
        this.onSuccessCallback = callback;
        return this;
    }

    public AsyncNotificationSender onError(Consumer<NotificationException> callback) {
        this.onErrorCallback = callback;
        return this;
    }

    public void shutdown() {
        executorService.shutdown();
    }

    @FunctionalInterface
    public interface NotificationSender {
        NotificationResult send(String channelName, NotificationMessage message) throws NotificationException;
    }

    public record BatchNotificationRequest(String channelName, NotificationMessage message) {
    }
}
