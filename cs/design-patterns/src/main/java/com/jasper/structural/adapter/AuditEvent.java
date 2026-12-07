package com.jasper.structural.adapter;

import java.time.Instant;

public record AuditEvent(String operator, String action, Instant occurredAt) {
}
