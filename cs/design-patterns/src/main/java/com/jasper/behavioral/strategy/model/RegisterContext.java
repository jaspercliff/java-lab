package com.jasper.behavioral.strategy.model;

public record RegisterContext(String userId, String username, String password, RegisterType registerType) {
}
