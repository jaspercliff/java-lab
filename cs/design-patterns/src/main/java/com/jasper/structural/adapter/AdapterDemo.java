package com.jasper.structural.adapter;

import java.time.Instant;

public class AdapterDemo {

    public static void main(String[] args) {
        AuditLogWriter writer = new LegacyAuditAdapter(new LegacyAuditService());

        writer.write(new AuditEvent("jasper", "UPDATE_USER", Instant.parse("2026-12-07T10:30:00Z")));
    }
}
