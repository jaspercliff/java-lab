package com.jasper.structural.bridge;

public class UrgentNotification extends Notification {
    public UrgentNotification(MessageSender sender) {
        super(sender);
    }
    @Override
    public void notify(String message) {
        sender.send("[加急] " + message);
    }
}
