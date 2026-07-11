package com.notifications.validator;

import com.notifications.message.EmailMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.PushMessage;
import com.notifications.message.SlackMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    private EmailValidator emailValidator;
    private SmsValidator smsValidator;
    private PushValidator pushValidator;
    private SlackValidator slackValidator;

    @BeforeEach
    void setUp() {
        emailValidator = new EmailValidator();
        smsValidator = new SmsValidator();
        pushValidator = new PushValidator();
        slackValidator = new SlackValidator();
    }

    @Test
    void shouldValidateValidEmail() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .build();

        assertTrue(emailValidator.isValid(email));
    }

    @Test
    void shouldRejectInvalidEmailFormat() {
        EmailMessage email = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Hello")
                .build();

        var result = emailValidator.validate(email);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Invalid email format")));
    }

    @Test
    void shouldRejectEmailWithEmptySubject() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("")
                .content("Hello")
                .build();

        var result = emailValidator.validate(email);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Subject is required")));
    }

    @Test
    void shouldRejectEmailWithEmptyContent() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("")
                .build();

        var result = emailValidator.validate(email);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Content is required")));
    }

    @Test
    void shouldRejectNullEmail() {
        var result = emailValidator.validate(null);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("cannot be null")));
    }

    @Test
    void shouldValidateEmailWithCcAndBcc() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .addCcRecipient("cc@example.com")
                .addBccRecipient("bcc@example.com")
                .build();

        assertTrue(emailValidator.isValid(email));
    }

    @Test
    void shouldRejectEmailWithInvalidCc() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test")
                .content("Hello")
                .addCcRecipient("invalid-cc")
                .build();

        var result = emailValidator.validate(email);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Invalid CC email format")));
    }

    @Test
    void shouldValidateValidSms() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Hello")
                .build();

        assertTrue(smsValidator.isValid(sms));
    }

    @Test
    void shouldRejectSmsWithInvalidPhoneFormat() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("123456")
                .content("Hello")
                .build();

        var result = smsValidator.validate(sms);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Invalid phone number format")));
    }

    @Test
    void shouldRejectSmsWithEmptyContent() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("")
                .build();

        var result = smsValidator.validate(sms);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Content is required")));
    }

    @Test
    void shouldRejectSmsWithLongContent() {
        String longContent = "a".repeat(1601);
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content(longContent)
                .build();

        var result = smsValidator.validate(sms);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("exceeds maximum length")));
    }

    @Test
    void shouldValidateValidPush() {
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("Test")
                .content("Hello")
                .build();

        assertTrue(pushValidator.isValid(push));
    }

    @Test
    void shouldRejectPushWithShortToken() {
        PushMessage push = PushMessage.builder()
                .recipient("short")
                .title("Test")
                .content("Hello")
                .build();

        var result = pushValidator.validate(push);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("too short")));
    }

    @Test
    void shouldRejectPushWithEmptyTitle() {
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("")
                .content("Hello")
                .build();

        var result = pushValidator.validate(push);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Title is required")));
    }

    @Test
    void shouldValidateValidSlack() {
        SlackMessage slack = SlackMessage.builder()
                .channel("#general")
                .content("Hello")
                .build();

        assertTrue(slackValidator.isValid(slack));
    }

    @Test
    void shouldRejectSlackWithEmptyChannel() {
        SlackMessage slack = SlackMessage.builder()
                .channel("")
                .content("Hello")
                .build();

        var result = slackValidator.validate(slack);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Channel is required")));
    }

    @Test
    void shouldRejectSlackWithEmptyContent() {
        SlackMessage slack = SlackMessage.builder()
                .channel("#general")
                .content("")
                .build();

        var result = slackValidator.validate(slack);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Content is required")));
    }

    @Test
    void shouldReturnMultipleErrors() {
        EmailMessage email = EmailMessage.builder()
                .recipient("")
                .subject("")
                .content("")
                .build();

        var result = emailValidator.validate(email);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().size() >= 3);
    }

    @Test
    void shouldFormatErrorMessage() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("invalid")
                .content("")
                .build();

        var result = smsValidator.validate(sms);
        String errorMessage = result.getErrorMessage();
        assertNotNull(errorMessage);
        assertFalse(errorMessage.isEmpty());
    }
}
