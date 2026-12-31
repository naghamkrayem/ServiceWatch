package com.example.service_watchproject.model;

public class ApplicationRecord {
    private String serviceId;
    private String name;
    private String host;
    private int healthPort;
    private boolean monitoringEnabled;

    public ApplicationRecord(String serviceId, String name,
                             String host, int healthPort,
                             boolean monitoringEnabled) {

        this.serviceId = serviceId;
        this.name = name;
        this.host = host;
        this.healthPort = healthPort;
        this.monitoringEnabled = monitoringEnabled;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getName() {
        return name;
    }

    public String getHost() {
        return host;
    }

    public int getHealthPort() {
        return healthPort;
    }

    public boolean isMonitoringEnabled() {
        return monitoringEnabled;
    }
}
