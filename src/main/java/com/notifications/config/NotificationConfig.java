package com.notifications.config;

import com.notifications.async.RetryPolicy;
import com.notifications.channel.EmailChannel;
import com.notifications.channel.NotificationChannel;
import com.notifications.channel.PushChannel;
import com.notifications.channel.SlackChannel;
import com.notifications.channel.SmsChannel;
import com.notifications.provider.FCMProvider;
import com.notifications.provider.MailgunProvider;
import com.notifications.provider.NotificationProvider;
import com.notifications.provider.SendGridProvider;
import com.notifications.provider.SlackWebhookProvider;
import com.notifications.provider.TwilioProvider;

import java.util.HashMap;
import java.util.Map;

public class NotificationConfig {

    private final Map<String, NotificationChannel> channels;
    private final boolean enableAsync;
    private final RetryPolicy retryPolicy;

    private NotificationConfig(Builder builder) {
        this.channels = new HashMap<>(builder.channels);
        this.enableAsync = builder.enableAsync;
        this.retryPolicy = builder.retryPolicy;
    }

    public static Builder builder() {
        return new Builder();
    }

    public NotificationChannel getChannel(String channelName) {
        if (channelName == null) {
            return null;
        }
        return channels.get(channelName.toUpperCase());
    }

    public Map<String, NotificationChannel> getChannels() {
        return Map.copyOf(channels);
    }

    public boolean isAsyncEnabled() {
        return enableAsync;
    }

    public RetryPolicy getRetryPolicy() {
        return retryPolicy;
    }

    public int getDefaultRetryAttempts() {
        return retryPolicy.getMaxAttempts();
    }

    public long getDefaultRetryDelayMillis() {
        return retryPolicy.getInitialDelayMillis();
    }

    public static class Builder {
        private final Map<String, NotificationChannel> channels = new HashMap<>();
        private boolean enableAsync = true;
        private RetryPolicy retryPolicy = RetryPolicy.defaultPolicy();

        public Builder enableAsync(boolean enableAsync) {
            this.enableAsync = enableAsync;
            return this;
        }

        public Builder retryPolicy(RetryPolicy retryPolicy) {
            this.retryPolicy = retryPolicy;
            return this;
        }

        public Builder defaultRetryAttempts(int attempts) {
            this.retryPolicy = RetryPolicy.builder()
                    .maxAttempts(attempts)
                    .initialDelayMillis(this.retryPolicy.getInitialDelayMillis())
                    .exponentialBackoff(this.retryPolicy.isExponentialBackoff())
                    .build();
            return this;
        }

        public Builder defaultRetryDelayMillis(long delayMillis) {
            this.retryPolicy = RetryPolicy.builder()
                    .maxAttempts(this.retryPolicy.getMaxAttempts())
                    .initialDelayMillis(delayMillis)
                    .exponentialBackoff(this.retryPolicy.isExponentialBackoff())
                    .build();
            return this;
        }

        public Builder addChannel(NotificationChannel channel) {
            if (channel == null) {
                throw new IllegalArgumentException("El canal no puede ser nulo");
            }
            this.channels.put(channel.getChannelName(), channel);
            return this;
        }

        public Builder configureEmail(String apiKey, String fromEmail, String fromName) {
            NotificationProvider provider = new SendGridProvider(apiKey, fromEmail, fromName);
            EmailChannel channel = new EmailChannel(provider);
            this.channels.put(channel.getChannelName(), channel);
            return this;
        }

        public Builder configureEmailWithMailgun(String apiKey, String domain, String fromEmail) {
            NotificationProvider provider = new MailgunProvider(apiKey, domain, fromEmail);
            EmailChannel channel = new EmailChannel(provider);
            this.channels.put(channel.getChannelName(), channel);
            return this;
        }

        public Builder configureSms(String accountSid, String authToken, String fromPhoneNumber) {
            NotificationProvider provider = new TwilioProvider(accountSid, authToken, fromPhoneNumber);
            SmsChannel channel = new SmsChannel(provider);
            this.channels.put(channel.getChannelName(), channel);
            return this;
        }

        public Builder configurePush(String serverKey, String projectId) {
            NotificationProvider provider = new FCMProvider(serverKey, projectId);
            PushChannel channel = new PushChannel(provider);
            this.channels.put(channel.getChannelName(), channel);
            return this;
        }

        public Builder configureSlack(String webhookUrl, String channel) {
            NotificationProvider provider = new SlackWebhookProvider(webhookUrl, channel);
            SlackChannel slackChannel = new SlackChannel(provider);
            this.channels.put(slackChannel.getChannelName(), slackChannel);
            return this;
        }

        public NotificationConfig build() {
            return new NotificationConfig(this);
        }
    }
}
