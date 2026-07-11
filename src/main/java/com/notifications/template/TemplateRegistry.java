package com.notifications.template;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TemplateRegistry {

    private final Map<String, Template> templates;

    private TemplateRegistry() {
        this.templates = new HashMap<>();
    }

    public static TemplateRegistry create() {
        return new TemplateRegistry();
    }

    public TemplateRegistry register(Template template) {
        templates.put(template.getName(), template);
        return this;
    }

    public TemplateRegistry register(String name, String templateText) {
        templates.put(name, SimpleTemplate.compile(name, templateText));
        return this;
    }

    public Optional<Template> getTemplate(String name) {
        return Optional.ofNullable(templates.get(name));
    }

    public String render(String templateName, Map<String, Object> variables) {
        Template template = templates.get(templateName);
        if (template == null) {
            throw new TemplateNotFoundException("Template not found: " + templateName);
        }
        return template.render(variables);
    }

    public boolean hasTemplate(String name) {
        return templates.containsKey(name);
    }

    public Set<String> getTemplateNames() {
        return java.util.Collections.unmodifiableSet(templates.keySet());
    }

    public int size() {
        return templates.size();
    }

    public TemplateRegistry remove(String name) {
        templates.remove(name);
        return this;
    }

    public void clear() {
        templates.clear();
    }

    public static class TemplateNotFoundException extends RuntimeException {
        public TemplateNotFoundException(String message) {
            super(message);
        }
    }
}
