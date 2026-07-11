package com.notifications.channel;

import com.notifications.core.NotificationException;
import com.notifications.core.NotificationResult;
import com.notifications.message.EmailMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.PushMessage;
import com.notifications.message.SlackMessage;
import com.notifications.provider.SendGridProvider;
import com.notifications.provider.TwilioProvider;
import com.notifications.provider.FCMProvider;
import com.notifications.provider.SlackWebhookProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChannelTest {

    private EmailChannel emailChannel;
    private SmsChannel smsChannel;
    private PushChannel pushChannel;
    private SlackChannel slackChannel;

    @BeforeEach
    void setUp() {
        emailChannel = new EmailChannel(new SendGridProvider("api-key", "test@example.com", "Test"));
        smsChannel = new SmsChannel(new TwilioProvider("AC123", "auth-token", "+1234567890"));
        pushChannel = new PushChannel(new FCMProvider("server-key", "project-id"));
        slackChannel = new SlackChannel(new SlackWebhookProvider("https://hooks.slack.com/test", "#general"));
    }

    @Test
    void shouldGetChannelName() {
        assertEquals("EMAIL", emailChannel.getChannelName());
        assertEquals("SMS", smsChannel.getChannelName());
        assertEquals("PUSH", pushChannel.getChannelName());
        assertEquals("SLACK", slackChannel.getChannelName());
    }

    @Test
    void shouldSendEmailNotification() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationResult result = emailChannel.send(email);

        assertTrue(result.isSuccess());
        assertEquals("EMAIL", result.getChannel());
    }

    @Test
    void shouldSendSmsNotification() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Hello")
                .build();

        NotificationResult result = smsChannel.send(sms);

        assertTrue(result.isSuccess());
        assertEquals("SMS", result.getChannel());
    }

    @Test
    void shouldSendPushNotification() {
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("Test")
                .content("Hello")
                .build();

        NotificationResult result = pushChannel.send(push);

        assertTrue(result.isSuccess());
        assertEquals("PUSH", result.getChannel());
    }

    @Test
    void shouldSendSlackNotification() {
        SlackMessage slack = SlackMessage.builder()
                .channel("#general")
                .content("Hello Slack")
                .build();

        NotificationResult result = slackChannel.send(slack);

        assertTrue(result.isSuccess());
        assertEquals("SLACK", result.getChannel());
    }

    @Test
    void shouldRejectWrongMessageType() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> emailChannel.send(sms));

        assertEquals("INVALID_MESSAGE_TYPE", exception.getErrorCode());
    }

    @Test
    void shouldRejectInvalidEmailMessage() {
        EmailMessage invalidEmail = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> emailChannel.send(invalidEmail));

        assertEquals("INVALID_MESSAGE", exception.getErrorCode());
    }

    @Test
    void shouldRejectInvalidSmsMessage() {
        SmsMessage invalidSms = SmsMessage.builder()
                .recipient("123456")
                .content("Hello")
                .build();

        NotificationException exception = assertThrows(NotificationException.class,
                () -> smsChannel.send(invalidSms));

        assertEquals("INVALID_MESSAGE", exception.getErrorCode());
    }

    @Test
    void shouldAddMultipleProviders() {
        EmailChannel channel = new EmailChannel();
        SendGridProvider sendgrid = new SendGridProvider("key1", "from1@example.com", "App1");
        com.notifications.provider.MailgunProvider mailgun = new com.notifications.provider.MailgunProvider("key2", "example.com", "from2@example.com");

        channel.addProvider(sendgrid);
        channel.addProvider(mailgun);

        assertEquals(2, channel.getProviders().size());
    }

    @Test
    void shouldSetActiveProvider() {
        EmailChannel channel = new EmailChannel();
        SendGridProvider sendgrid = new SendGridProvider("key1", "from1@example.com", "App1");
        com.notifications.provider.MailgunProvider mailgun = new com.notifications.provider.MailgunProvider("key2", "example.com", "from2@example.com");

        channel.addProvider(sendgrid);
        channel.addProvider(mailgun);
        channel.setActiveProvider(mailgun);

        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        NotificationResult result = channel.send(email);
        assertEquals("Mailgun", result.getProvider());
    }

    @Test
    void shouldRejectProviderWithWrongType() {
        EmailChannel channel = new EmailChannel();
        TwilioProvider twilio = new TwilioProvider("AC123", "auth-token", "+1234567890");

        assertThrows(IllegalArgumentException.class, () -> channel.addProvider(twilio));
    }

    @Test
    void shouldRejectSettingUnaddedProvider() {
        EmailChannel channel = new EmailChannel();
        SendGridProvider sendgrid = new SendGridProvider("key1", "from1@example.com", "App1");

        assertThrows(IllegalArgumentException.class, () -> channel.setActiveProvider(sendgrid));
    }

    @Test
    void shouldSupportAsync() {
        assertTrue(emailChannel.supportsAsync());
        assertTrue(smsChannel.supportsAsync());
        assertTrue(pushChannel.supportsAsync());
        assertTrue(slackChannel.supportsAsync());
    }

    @Test
    void shouldHaveDefaultRetrySettings() {
        assertEquals(3, emailChannel.getMaxRetryAttempts());
        assertEquals(1000L, emailChannel.getRetryDelayMillis());
    }
}
