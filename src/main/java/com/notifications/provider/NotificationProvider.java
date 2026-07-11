package com.notifications.provider;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;

public interface NotificationProvider {

    String getProviderName();

    String getProviderType();

    NotificationResult send(String recipient, String subject, String content, java.util.Map<String, Object> options) throws NotificationException;

    default boolean isConfigured() {
        return true;
    }

    default int getTimeoutSeconds() {
        return 30;
    }
}
