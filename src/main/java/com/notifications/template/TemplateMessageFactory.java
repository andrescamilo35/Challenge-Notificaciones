package com.notifications.template;

import com.notifications.message.EmailMessage;
import com.notifications.message.NotificationMessage;
import com.notifications.message.PushMessage;
import com.notifications.message.SmsMessage;
import com.notifications.message.SlackMessage;

import java.util.Map;

public class TemplateMessageFactory {

    private final TemplateRegistry registry;

    public TemplateMessageFactory(TemplateRegistry registry) {
        this.registry = registry;
    }

    public static TemplateMessageFactory create(TemplateRegistry registry) {
        return new TemplateMessageFactory(registry);
    }

    public EmailMessage createEmail(String templateName, String recipient, Map<String, Object> variables) {
        Template template = registry.getTemplate(templateName)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + templateName));

        String subject = template.render(variables);
        String content = template.render(variables);

        return EmailMessage.builder()
                .recipient(recipient)
                .subject(subject)
                .content(content)
                .metadata("template", templateName)
                .build();
    }

    public EmailMessage createEmail(String templateName, String recipient, String subjectTemplate,
                                    String contentTemplate, Map<String, Object> variables) {
        Template subjectTpl = registry.getTemplate(subjectTemplate)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + subjectTemplate));
        Template contentTpl = registry.getTemplate(contentTemplate)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + contentTemplate));

        return EmailMessage.builder()
                .recipient(recipient)
                .subject(subjectTpl.render(variables))
                .content(contentTpl.render(variables))
                .metadata("template", templateName)
                .build();
    }

    public SmsMessage createSms(String templateName, String recipient, Map<String, Object> variables) {
        Template template = registry.getTemplate(templateName)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + templateName));

        return SmsMessage.builder()
                .recipient(recipient)
                .content(template.render(variables))
                .metadata("template", templateName)
                .build();
    }

    public PushMessage createPush(String templateName, String recipient, Map<String, Object> variables) {
        Template template = registry.getTemplate(templateName)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + templateName));

        String rendered = template.render(variables);

        return PushMessage.builder()
                .recipient(recipient)
                .title(rendered)
                .content(rendered)
                .metadata("template", templateName)
                .build();
    }

    public PushMessage createPush(String templateName, String recipient, String titleTemplate,
                                  String contentTemplate, Map<String, Object> variables) {
        Template titleTpl = registry.getTemplate(titleTemplate)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + titleTemplate));
        Template contentTpl = registry.getTemplate(contentTemplate)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + contentTemplate));

        return PushMessage.builder()
                .recipient(recipient)
                .title(titleTpl.render(variables))
                .content(contentTpl.render(variables))
                .metadata("template", templateName)
                .build();
    }

    public SlackMessage createSlack(String templateName, String channel, Map<String, Object> variables) {
        Template template = registry.getTemplate(templateName)
                .orElseThrow(() -> new TemplateRegistry.TemplateNotFoundException(
                        "Template not found: " + templateName));

        return SlackMessage.builder()
                .channel(channel)
                .content(template.render(variables))
                .metadata("template", templateName)
                .build();
    }
}
