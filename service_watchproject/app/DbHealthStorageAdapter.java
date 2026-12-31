package com.example.service_watchproject.app;

import com.example.service_watchproject.dal.HealthCheckRepository;
import com.example.service_watchproject.health.HealthCheckResult;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class DbHealthStorageAdapter {
    private final HealthCheckRepository healthCheckRepository;

    public DbHealthStorageAdapter() {
        this(new HealthCheckRepository());
    }

    public DbHealthStorageAdapter(HealthCheckRepository healthCheckRepository) {
        this.healthCheckRepository = healthCheckRepository;
    }

    public void record(HealthCheckResult result) {
        if (result == null) {
            return;
        }
        try {
            Integer responseMs = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, result.elapsedMillis()));
            String failureReason = "OK".equals(result.reason()) ? null : result.reason();

            healthCheckRepository.saveHealthCheck(
                    result.serviceId(),
                    LocalDateTime.now(ZoneOffset.UTC),
                    result.status().name(),
                    responseMs,
                    failureReason
            );
        } catch (SQLException e) {
            System.err.println("Failed to save health check for " + result.serviceId() + ": " + e.getMessage());
        }
    }
}
