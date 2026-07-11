package com.notifications.message;

import java.util.Map;

public interface NotificationMessage {

    String getRecipient();

    String getContent();

    String getSubject();

    Map<String, Object> getMetadata();

    default boolean isValid() {
        return getRecipient() != null && !getRecipient().isEmpty();
    }
}
