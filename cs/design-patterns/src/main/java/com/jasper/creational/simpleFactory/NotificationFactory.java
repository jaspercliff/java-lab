package com.jasper.creational.simpleFactory;

import java.util.Objects;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class NotificationFactory {

    private NotificationFactory() {
    }

    public static Notifier create(final String channel) {
        Objects.requireNonNull(channel, "channel must not be null");
        return switch (channel) {
            case "sms" -> new SmsNotifier();
            case "email" -> new EmailNotifier();
            case "push" -> new PushNotifier();
            default -> throw new IllegalArgumentException("unsupported channel: " + channel);
        };
    }
}

