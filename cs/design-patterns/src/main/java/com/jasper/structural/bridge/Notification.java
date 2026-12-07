package com.jasper.structural.bridge;

public abstract class Notification {
    protected final MessageSender sender;
    protected Notification(MessageSender sender) {
        this.sender = sender;
    }
    public abstract void notify(String message);
}
