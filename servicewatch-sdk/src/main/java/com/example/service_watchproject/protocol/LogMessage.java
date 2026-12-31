package com.example.service_watchproject.protocol;

public record LogMessage(
        String serviceId,
        String timestamp,
        LogSeverity severity,
        String message
) {}
