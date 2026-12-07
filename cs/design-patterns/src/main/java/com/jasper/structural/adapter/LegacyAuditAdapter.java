package com.jasper.structural.adapter;

public class LegacyAuditAdapter implements AuditLogWriter {

    private final LegacyAuditService legacyAuditService;

    public LegacyAuditAdapter(LegacyAuditService legacyAuditService) {
        this.legacyAuditService = legacyAuditService;
    }

    @Override
    public void write(AuditEvent event) {
        // 旧服务只接收毫秒时间戳，因此由适配器把 Instant 转成兼容参数。
        long timestampMillis = event.occurredAt().toEpochMilli();
        legacyAuditService.appendLog(event.operator(), event.action(), timestampMillis);
    }
}
