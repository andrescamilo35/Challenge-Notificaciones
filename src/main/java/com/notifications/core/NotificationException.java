package com.notifications.core;

public class NotificationException extends RuntimeException {

    private final String errorCode;
    private final String channel;
    private final ErrorType errorType;

    public enum ErrorType {
        VALIDATION_ERROR,
        PROVIDER_ERROR,
        CONFIGURATION_ERROR,
        NETWORK_ERROR,
        TIMEOUT_ERROR,
        UNKNOWN_ERROR
    }

    public NotificationException(String message, String errorCode, String channel, ErrorType errorType) {
        super(message);
        this.errorCode = errorCode;
        this.channel = channel;
        this.errorType = errorType;
    }

    public NotificationException(String message, String errorCode, String channel, ErrorType errorType, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.channel = channel;
        this.errorType = errorType;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getChannel() {
        return channel;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    @Override
    public String toString() {
        return "NotificationException{" +
                "message='" + getMessage() + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", channel='" + channel + '\'' +
                ", errorType=" + errorType +
                '}';
    }
}
