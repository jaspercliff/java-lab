package com.jasper.structural.adapter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LegacyAuditService {

    public void appendLog(String operatorName, String operation, long timestampMillis) {
        log.info("legacy audit: operator={}, operation={}, timestamp={} ", operatorName, operation, timestampMillis);
    }
}
