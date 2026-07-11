package com.notifications.template;

import java.util.Map;

public interface Template {

    String getName();

    String render(Map<String, Object> variables);

    default String render(String key, Object value) {
        return render(Map.of(key, value));
    }

    default String render(String key1, Object value1, String key2, Object value2) {
        return render(Map.of(key1, value1, key2, value2));
    }

    default String render(String key1, Object value1, String key2, Object value2, String key3, Object value3) {
        return render(Map.of(key1, value1, key2, value2, key3, value3));
    }
}
