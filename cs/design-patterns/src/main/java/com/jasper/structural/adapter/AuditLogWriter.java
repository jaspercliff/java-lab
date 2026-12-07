package com.jasper.structural.adapter;

public interface AuditLogWriter {

    void write(AuditEvent event);
}
