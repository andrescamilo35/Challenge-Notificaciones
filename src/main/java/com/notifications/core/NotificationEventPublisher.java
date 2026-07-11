package com.notifications.core;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationEventPublisher {

    private final List<NotificationEventListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(NotificationEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(NotificationEventListener listener) {
        listeners.remove(listener);
    }

    public void publishEvent(NotificationEvent event) {
        for (NotificationEventListener listener : listeners) {
            try {
                switch (event.type()) {
                    case SENT -> listener.onNotificationSent(event);
                    case FAILED -> listener.onNotificationFailed(event);
                    case RETRYING -> listener.onNotificationRetrying(event);
                }
            } catch (Exception e) {
                // Ignorar excepciones del escuchador para evitar interrumpir el flujo de notificaciones
            }
        }
    }

    public interface NotificationEventListener {
        void onNotificationSent(NotificationEvent event);
        void onNotificationFailed(NotificationEvent event);
        void onNotificationRetrying(NotificationEvent event);
    }

    public record NotificationEvent(
            EventType type,
            String notificationId,
            String channel,
            String provider,
            String recipient,
            String errorMessage,
            int attemptNumber
    ) {
        public enum EventType {
            SENT,
            FAILED,
            RETRYING
        }
    }
}
