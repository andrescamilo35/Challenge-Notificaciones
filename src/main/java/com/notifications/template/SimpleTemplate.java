package com.notifications.template;

import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimpleTemplate implements Template {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    private final String name;
    private final String templateText;
    private final Set<String> requiredVariables;

    private SimpleTemplate(Builder builder) {
        this.name = builder.name;
        this.templateText = builder.templateText;
        this.requiredVariables = extractVariables(builder.templateText);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static SimpleTemplate compile(String templateText) {
        return builder()
                .templateText(templateText)
                .build();
    }

    public static SimpleTemplate compile(String name, String templateText) {
        return builder()
                .name(name)
                .templateText(templateText)
                .build();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String render(Map<String, Object> variables) {
        if (variables == null) {
            variables = Map.of();
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(templateText);

        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            String variableName = matcher.group(1);
            Object value = variables.get(variableName);
            String replacement = value != null ? value.toString() : "";
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(stringBuffer);

        return stringBuffer.toString();
    }

    public Set<String> getRequiredVariables() {
        return requiredVariables;
    }

    public boolean hasAllVariables(Map<String, Object> variables) {
        return variables != null && requiredVariables.stream()
                .allMatch(variables::containsKey);
    }

    public String getTemplateText() {
        return templateText;
    }

    private Set<String> extractVariables(String template) {
        var vars = new java.util.HashSet<String>();
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        while (matcher.find()) {
            vars.add(matcher.group(1));
        }
        return java.util.Collections.unmodifiableSet(vars);
    }

    public static class Builder {
        private String name = "unnamed";
        private String templateText;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder templateText(String templateText) {
            this.templateText = templateText;
            return this;
        }

        public SimpleTemplate build() {
            if (templateText == null || templateText.isEmpty()) {
                throw new IllegalArgumentException("El texto de la plantilla es obligatorio");
            }
            return new SimpleTemplate(this);
        }
    }
}
