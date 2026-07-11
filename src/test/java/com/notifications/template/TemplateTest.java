package com.notifications.template;

import com.notifications.message.EmailMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.PushMessage;
import com.notifications.message.SlackMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TemplateTest {

    private TemplateRegistry registry;

    @BeforeEach
    void setUp() {
        registry = TemplateRegistry.create();
        registry.register("welcome", "Welcome {{name}} to our platform!");
        registry.register("otp", "Your OTP is {{code}}. It expires in {{minutes}} minutes.");
        registry.register("order-confirmed", "Hello {{name}}, your order #{{orderId}} has been confirmed.");
    }

    @Test
    void shouldCompileTemplate() {
        SimpleTemplate template = SimpleTemplate.compile("Hello {{name}}!");

        assertNotNull(template);
        assertEquals("Hello World!", template.render(Map.of("name", "World")));
    }

    @Test
    void shouldCompileNamedTemplate() {
        SimpleTemplate template = SimpleTemplate.compile("greeting", "Hi {{name}}!");

        assertEquals("greeting", template.getName());
        assertEquals("Hi John!", template.render(Map.of("name", "John")));
    }

    @Test
    void shouldExtractRequiredVariables() {
        SimpleTemplate template = SimpleTemplate.compile("{{name}} {{code}} {{action}}");

        assertEquals(3, template.getRequiredVariables().size());
        assertTrue(template.getRequiredVariables().contains("name"));
        assertTrue(template.getRequiredVariables().contains("code"));
        assertTrue(template.getRequiredVariables().contains("action"));
    }

    @Test
    void shouldCheckAllVariablesPresent() {
        SimpleTemplate template = SimpleTemplate.compile("{{name}} {{code}}");

        assertTrue(template.hasAllVariables(Map.of("name", "John", "code", "123")));
        assertFalse(template.hasAllVariables(Map.of("name", "John")));
        assertFalse(template.hasAllVariables(null));
    }

    @Test
    void shouldHandleMissingVariables() {
        SimpleTemplate template = SimpleTemplate.compile("Hello {{name}}, your code is {{code}}");

        String result = template.render(Map.of("name", "John"));
        assertEquals("Hello John, your code is ", result);
    }

    @Test
    void shouldHandleNullVariables() {
        SimpleTemplate template = SimpleTemplate.compile("Hello {{name}}!");

        String result = template.render((Map<String, Object>) null);
        assertEquals("Hello !", result);
    }

    @Test
    void shouldRenderWithSingleVariableConvenience() {
        SimpleTemplate template = SimpleTemplate.compile("Hello {{name}}!");

        String result = template.render("name", "World");
        assertEquals("Hello World!", result);
    }

    @Test
    void shouldRenderWithTwoVariablesConvenience() {
        SimpleTemplate template = SimpleTemplate.compile("{{greeting}} {{name}}!");

        String result = template.render("greeting", "Hi", "name", "World");
        assertEquals("Hi World!", result);
    }

    @Test
    void shouldRenderWithThreeVariablesConvenience() {
        SimpleTemplate template = SimpleTemplate.compile("{{a}} {{b}} {{c}}");

        String result = template.render("a", "1", "b", "2", "c", "3");
        assertEquals("1 2 3", result);
    }

    @Test
    void shouldThrowOnEmptyTemplateText() {
        assertThrows(IllegalArgumentException.class, () ->
                SimpleTemplate.builder().build());
    }

    @Test
    void shouldRegisterTemplate() {
        registry.register("test", "Test {{value}}");

        assertTrue(registry.hasTemplate("test"));
        assertEquals(4, registry.size());
    }

    @Test
    void shouldRegisterTemplateObject() {
        SimpleTemplate template = SimpleTemplate.compile("custom", "Custom {{val}}");
        registry.register(template);

        assertTrue(registry.hasTemplate("custom"));
    }

    @Test
    void shouldGetTemplate() {
        var template = registry.getTemplate("welcome");

        assertTrue(template.isPresent());
        assertEquals("welcome", template.get().getName());
    }

    @Test
    void shouldReturnEmptyForMissingTemplate() {
        var template = registry.getTemplate("nonexistent");

        assertFalse(template.isPresent());
    }

    @Test
    void shouldRenderFromRegistry() {
        String result = registry.render("welcome", Map.of("name", "Alice"));

        assertEquals("Welcome Alice to our platform!", result);
    }

    @Test
    void shouldThrowOnMissingRegistryTemplate() {
        assertThrows(TemplateRegistry.TemplateNotFoundException.class, () ->
                registry.render("nonexistent", Map.of()));
    }

    @Test
    void shouldRemoveTemplate() {
        registry.remove("welcome");

        assertFalse(registry.hasTemplate("welcome"));
        assertEquals(2, registry.size());
    }

    @Test
    void shouldClearRegistry() {
        registry.clear();

        assertEquals(0, registry.size());
    }

    @Test
    void shouldGetTemplateNames() {
        var names = registry.getTemplateNames();

        assertEquals(3, names.size());
        assertTrue(names.contains("welcome"));
        assertTrue(names.contains("otp"));
        assertTrue(names.contains("order-confirmed"));
    }

    @Test
    void shouldCreateEmailFromTemplate() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        EmailMessage email = factory.createEmail("welcome", "user@example.com",
                Map.of("name", "John"));

        assertEquals("user@example.com", email.getRecipient());
        assertEquals("Welcome John to our platform!", email.getContent());
    }

    @Test
    void shouldCreateEmailWithSeparateTemplates() {
        registry.register("subject", "Order {{status}}");
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        EmailMessage email = factory.createEmail("order", "user@example.com",
                "subject", "welcome", Map.of("name", "John", "status", "Confirmed"));

        assertEquals("Order Confirmed", email.getSubject());
        assertEquals("Welcome John to our platform!", email.getContent());
    }

    @Test
    void shouldCreateSmsFromTemplate() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        SmsMessage sms = factory.createSms("otp", "+15551234567",
                Map.of("code", "123456", "minutes", "5"));

        assertEquals("+15551234567", sms.getRecipient());
        assertEquals("Your OTP is 123456. It expires in 5 minutes.", sms.getContent());
    }

    @Test
    void shouldCreatePushFromTemplate() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        PushMessage push = factory.createPush("welcome", "device-token-abc123def456",
                Map.of("name", "John"));

        assertEquals("device-token-abc123def456", push.getRecipient());
        assertEquals("Welcome John to our platform!", push.getTitle());
        assertEquals("Welcome John to our platform!", push.getContent());
    }

    @Test
    void shouldCreatePushWithSeparateTemplates() {
        registry.register("push-title", "New {{type}}");
        registry.register("push-content", "You have a new {{type}} from {{sender}}");
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        PushMessage push = factory.createPush("notification", "device-token-abc123def456",
                "push-title", "push-content",
                Map.of("type", "message", "sender", "Alice"));

        assertEquals("New message", push.getTitle());
        assertEquals("You have a new message from Alice", push.getContent());
    }

    @Test
    void shouldCreateSlackFromTemplate() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        SlackMessage slack = factory.createSlack("welcome", "#general",
                Map.of("name", "Team"));

        assertEquals("#general", slack.getChannel());
        assertEquals("Welcome Team to our platform!", slack.getContent());
    }

    @Test
    void shouldThrowOnMissingTemplateInFactory() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        assertThrows(TemplateRegistry.TemplateNotFoundException.class, () ->
                factory.createEmail("nonexistent", "user@example.com", Map.of()));
    }

    @Test
    void shouldRenderOtpTemplate() {
        String result = registry.render("otp", Map.of("code", "654321", "minutes", "10"));

        assertEquals("Your OTP is 654321. It expires in 10 minutes.", result);
    }

    @Test
    void shouldRenderOrderTemplate() {
        String result = registry.render("order-confirmed",
                Map.of("name", "Maria", "orderId", "ORD-789"));

        assertEquals("Hello Maria, your order #ORD-789 has been confirmed.", result);
    }

    @Test
    void shouldReuseTemplates() {
        TemplateMessageFactory factory = TemplateMessageFactory.create(registry);

        EmailMessage email1 = factory.createEmail("welcome", "user1@example.com", Map.of("name", "Alice"));
        EmailMessage email2 = factory.createEmail("welcome", "user2@example.com", Map.of("name", "Bob"));

        assertEquals("Welcome Alice to our platform!", email1.getContent());
        assertEquals("Welcome Bob to our platform!", email2.getContent());
    }
}
