package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.NotificationMessage;

public interface NotificationChannel {

    String getChannelName();

    NotificationResult send(NotificationMessage message) throws NotificationException;

    default boolean supportsAsync() {
        return true;
    }

    default int getMaxRetryAttempts() {
        return 3;
    }

    default long getRetryDelayMillis() {
        return 1000L;
    }
}
