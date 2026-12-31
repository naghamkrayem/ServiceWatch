package com.example.service_watchproject.protocol.sdk;

public class ServiceWatchConfig {
    public static final int DEFAULT_QUEUE_CAPACITY = 100;
    public static final int DEFAULT_CONNECT_TIMEOUT_MS = 3000;
    public static final int DEFAULT_READ_TIMEOUT_MS = 3000;
    public static final long DEFAULT_RECONNECT_DELAY_MS = 1000L;

    private final String serviceId;
    private final String collectorHost;
    private final int collectorPort;
    private final int queueCapacity;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;
    private final long reconnectDelayMs;

    public ServiceWatchConfig(String serviceId, String collectorHost, int collectorPort) {
        this(serviceId, collectorHost, collectorPort, DEFAULT_QUEUE_CAPACITY);
    }

    public ServiceWatchConfig(String serviceId, String collectorHost, int collectorPort, int queueCapacity) {
        this(
                serviceId,
                collectorHost,
                collectorPort,
                queueCapacity,
                DEFAULT_CONNECT_TIMEOUT_MS,
                DEFAULT_READ_TIMEOUT_MS,
                DEFAULT_RECONNECT_DELAY_MS
        );
    }

    public ServiceWatchConfig(
            String serviceId,
            String collectorHost,
            int collectorPort,
            int queueCapacity,
            int connectTimeoutMs,
            int readTimeoutMs,
            long reconnectDelayMs
    ) {
        if (serviceId == null || serviceId.isBlank()) {
            throw new IllegalArgumentException("serviceId must not be null or blank");
        }
        if (collectorHost == null || collectorHost.isBlank()) {
            throw new IllegalArgumentException("collectorHost must not be null or blank");
        }
        if (collectorPort < 1 || collectorPort > 65535) {
            throw new IllegalArgumentException("collectorPort must be between 1 and 65535");
        }
        if (queueCapacity < 1) {
            throw new IllegalArgumentException("queueCapacity must be at least 1");
        }
        if (connectTimeoutMs < 1 || readTimeoutMs < 1 || reconnectDelayMs < 0) {
            throw new IllegalArgumentException("Invalid timeout or reconnect delay");
        }

        this.serviceId = serviceId.trim();
        this.collectorHost = collectorHost.trim();
        this.collectorPort = collectorPort;
        this.queueCapacity = queueCapacity;
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.reconnectDelayMs = reconnectDelayMs;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getCollectorHost() {
        return collectorHost;
    }

    public int getCollectorPort() {
        return collectorPort;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public long getReconnectDelayMs() {
        return reconnectDelayMs;
    }
}