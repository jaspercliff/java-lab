package com.jasper.creational.propotype;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author jasper
 * @since 2026-12-02 <br>
 */
public final class MailTemplateRegistry {

    private final Map<String, MailTemplate> prototypes = new HashMap<>();

    public MailTemplateRegistry() {
        prototypes.put("welcome", new MailTemplate("欢迎使用", List.of("user@example.com")));
        prototypes.put("reset", new MailTemplate("重置密码", List.of("user@example.com")));
    }

    public MailTemplate create(final String key) {
        final MailTemplate prototype = prototypes.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("mail template not found: " + key);
        }
        return prototype.copy();
    }
}
