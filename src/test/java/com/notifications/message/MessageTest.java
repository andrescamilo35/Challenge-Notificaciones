package com.notifications.message;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void shouldBuildEmailMessage() {
        EmailMessage email = EmailMessage.builder()
                .recipient("user@example.com")
                .subject("Test Subject")
                .content("Test Content")
                .htmlContent("<p>Test HTML</p>")
                .replyTo("reply@example.com")
                .addCcRecipient("cc@example.com")
                .addBccRecipient("bcc@example.com")
                .metadata("priority", "high")
                .build();

        assertEquals("user@example.com", email.getRecipient());
        assertEquals("Test Subject", email.getSubject());
        assertEquals("Test Content", email.getContent());
        assertEquals("<p>Test HTML</p>", email.getHtmlContent());
        assertEquals("reply@example.com", email.getReplyTo());
        assertEquals(List.of("cc@example.com"), email.getCcRecipients());
        assertEquals(List.of("bcc@example.com"), email.getBccRecipients());
        assertEquals("high", email.getMetadata().get("priority"));
        assertTrue(email.isValid());
    }

    @Test
    void shouldBuildSmsMessage() {
        SmsMessage sms = SmsMessage.builder()
                .recipient("+15551234567")
                .content("Hello World")
                .senderId("MyApp")
                .metadata("campaign", "welcome")
                .build();

        assertEquals("+15551234567", sms.getRecipient());
        assertEquals("Hello World", sms.getContent());
        assertEquals("MyApp", sms.getSenderId());
        assertEquals("welcome", sms.getMetadata().get("campaign"));
        assertNull(sms.getSubject());
        assertTrue(sms.isValid());
    }

    @Test
    void shouldBuildPushMessage() {
        PushMessage push = PushMessage.builder()
                .recipient("device-token-abc123def456")
                .title("New Notification")
                .content("You have a new message")
                .imageUrl("https://example.com/image.png")
                .clickAction("OPEN_APP")
                .badge(5)
                .sound("alert")
                .channel("messages")
                .data("messageId", "12345")
                .metadata("source", "chat")
                .build();

        assertEquals("device-token-abc123def456", push.getRecipient());
        assertEquals("New Notification", push.getTitle());
        assertEquals("New Notification", push.getSubject());
        assertEquals("You have a new message", push.getContent());
        assertEquals("https://example.com/image.png", push.getImageUrl());
        assertEquals("OPEN_APP", push.getClickAction());
        assertEquals(5, push.getBadge());
        assertEquals("alert", push.getSound());
        assertEquals("messages", push.getChannel());
        assertEquals("12345", push.getData().get("messageId"));
        assertEquals("chat", push.getMetadata().get("source"));
        assertTrue(push.isValid());
    }

    @Test
    void shouldBuildSlackMessage() {
        SlackMessage slack = SlackMessage.builder()
                .channel("#general")
                .content("Hello Slack!")
                .username("TestBot")
                .iconEmoji(":robot:")
                .addAttachment(new SlackMessage.SlackAttachment("#FF0000", "Alert", "Something happened", null))
                .addBlock(new SlackMessage.SlackBlock("section", "Block content"))
                .metadata("thread", "12345")
                .build();

        assertEquals("#general", slack.getChannel());
        assertEquals("Hello Slack!", slack.getContent());
        assertEquals("TestBot", slack.getUsername());
        assertEquals(":robot:", slack.getIconEmoji());
        assertEquals(1, slack.getAttachments().size());
        assertEquals(1, slack.getBlocks().size());
        assertEquals("12345", slack.getMetadata().get("thread"));
        assertTrue(slack.isValid());
    }

    @Test
    void shouldRejectInvalidEmailMessage() {
        EmailMessage invalidEmail = EmailMessage.builder()
                .recipient("invalid-email")
                .subject("Test")
                .content("Hello")
                .build();

        assertFalse(invalidEmail.isValid());
    }

    @Test
    void shouldRejectInvalidSmsMessage() {
        SmsMessage invalidSms = SmsMessage.builder()
                .recipient("123456")
                .content("Hello")
                .build();

        assertFalse(invalidSms.isValid());
    }

    @Test
    void shouldRejectEmptyPushMessage() {
        PushMessage invalidPush = PushMessage.builder()
                .recipient("device-token")
                .title("")
                .content("")
                .build();

        assertFalse(invalidPush.isValid());
    }

    @Test
    void shouldRejectEmptySlackMessage() {
        SlackMessage invalidSlack = SlackMessage.builder()
                .channel("")
                .content("")
                .build();

        assertFalse(invalidSlack.isValid());
    }

    @Test
    void shouldCreateEmailAttachment() {
        EmailMessage.Attachment attachment = new EmailMessage.Attachment(
                "test.txt",
                "Hello".getBytes(),
                "text/plain"
        );

        assertEquals("test.txt", attachment.filename());
        assertEquals("text/plain", attachment.contentType());
        assertArrayEquals("Hello".getBytes(), attachment.content());
    }

    @Test
    void shouldCreateSlackAttachment() {
        SlackMessage.SlackAttachment attachment = new SlackMessage.SlackAttachment(
                "#00FF00",
                "Success",
                "Operation completed",
                "Pre-text"
        );

        assertEquals("#00FF00", attachment.color());
        assertEquals("Success", attachment.title());
        assertEquals("Operation completed", attachment.text());
        assertEquals("Pre-text", attachment.pretext());
    }

    @Test
    void shouldCreateSlackBlock() {
        SlackMessage.SlackBlock block = new SlackMessage.SlackBlock(
                "section",
                "Block text content"
        );

        assertEquals("section", block.type());
        assertEquals("Block text content", block.text());
    }

    @Test
    void shouldThrowExceptionWhenBuildingEmailWithNullRecipient() {
        assertThrows(NullPointerException.class, () ->
                EmailMessage.builder()
                        .subject("Test")
                        .content("Hello")
                        .build());
    }

    @Test
    void shouldThrowExceptionWhenBuildingSmsWithNullContent() {
        assertThrows(NullPointerException.class, () ->
                SmsMessage.builder()
                        .recipient("+15551234567")
                        .build());
    }

    @Test
    void shouldThrowExceptionWhenBuildingPushWithNullTitle() {
        assertThrows(NullPointerException.class, () ->
                PushMessage.builder()
                        .recipient("device-token")
                        .content("Hello")
                        .build());
    }

    @Test
    void shouldThrowExceptionWhenBuildingSlackWithNullChannel() {
        assertThrows(NullPointerException.class, () ->
                SlackMessage.builder()
                        .content("Hello")
                        .build());
    }
}
