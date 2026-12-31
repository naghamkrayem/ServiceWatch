package com.example.service_watchproject.health;

public record HealthCheckResult(
        String serviceId,
        HealthStatus status,
        long elapsedMillis,
        String reason
) {}