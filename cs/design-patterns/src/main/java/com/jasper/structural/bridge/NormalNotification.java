package com.jasper.structural.bridge;

public class NormalNotification extends Notification {
    public NormalNotification(MessageSender sender) {
        super(sender);
    }
    @Override
    public void notify(String message) {
        sender.send("[普通] " + message);
    }
}
