package com.example.service_watchproject.app;

import com.example.service_watchproject.collector.LogCollectorServer;
import com.example.service_watchproject.dal.ApplicationRepository;
import com.example.service_watchproject.dal.LogRepository;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

public class DbLogStorageAdapter implements LogCollectorServer.LogStorage {
    private final ApplicationRepository applicationRepository;
    private final LogRepository logRepository;

    public DbLogStorageAdapter() {
        this(new ApplicationRepository(), new LogRepository());
    }

    public DbLogStorageAdapter(ApplicationRepository applicationRepository, LogRepository logRepository) {
        this.applicationRepository = applicationRepository;
        this.logRepository = logRepository;
    }

    @Override
    public boolean isServiceRegistered(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            return false;
        }
        try {
            return applicationRepository.exists(serviceId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check registered service: " + serviceId, e);
        }
    }

    @Override
    public void saveLog(String serviceId, String timestamp, String severity, String message) throws Exception {
        LocalDateTime eventTime = parseEventTimestamp(timestamp);
        logRepository.save(serviceId, eventTime, severity, message);
    }

    private LocalDateTime parseEventTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) {
            return LocalDateTime.now(ZoneOffset.UTC);
        }
        try {
            return Instant.parse(timestamp).atZone(ZoneOffset.UTC).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(timestamp);
            } catch (DateTimeParseException alsoIgnored) {
                return LocalDateTime.now(ZoneOffset.UTC);
            }
        }
    }
}
