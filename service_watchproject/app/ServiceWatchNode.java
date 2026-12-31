package com.example.service_watchproject.app;

import com.example.service_watchproject.collector.LogCollectorServer;
import com.example.service_watchproject.health.HealthCheckResult;
import com.example.service_watchproject.health.HealthChecker;
import com.example.service_watchproject.health.HealthMonitorService;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ServiceWatchNode {

    private final int collectorPort;
    private final LogCollectorServer.LogStorage storage;
    private final HealthMonitorService healthMonitor;

    private final ExecutorService serverExecutor =
            Executors.newSingleThreadExecutor();

    private LogCollectorServer collectorServer;

    // Constructor
    public ServiceWatchNode(
            int collectorPort,
            int healthTimeoutMillis,
            LogCollectorServer.LogStorage storage,
            Consumer<HealthCheckResult> onHealthUpdate
    ) {
        this.collectorPort = collectorPort;
        this.storage = storage;

        this.healthMonitor = new HealthMonitorService(
                new HealthChecker(healthTimeoutMillis),
                onHealthUpdate
        );
    }

    // Existing method: static monitoring
    public void start(
            List<HealthMonitorService.MonitoredApp> appsToMonitor
    ) {

        collectorServer = new LogCollectorServer(
                collectorPort,
                storage
        );

        serverExecutor.submit(() -> {
            try {
                collectorServer.start();
            } catch (IOException e) {
                System.err.println(
                        "[CENTRAL] Collector error: " + e.getMessage()
                );
            }
        });

        for (HealthMonitorService.MonitoredApp app : appsToMonitor) {
            healthMonitor.registerApp(app);
        }
    }

    // New method: dynamic monitoring
    public void startDynamic(
            Supplier<List<HealthMonitorService.MonitoredApp>> appSupplier
    ) {

        collectorServer = new LogCollectorServer(
                collectorPort,
                storage
        );

        serverExecutor.submit(() -> {
            try {
                collectorServer.start();
            } catch (IOException e) {
                System.err.println(
                        "[CENTRAL] Collector error: " + e.getMessage()
                );
            }
        });

        healthMonitor.startDynamicMonitoring(appSupplier);
    }

    // Get health monitor
    public HealthMonitorService getHealthMonitor() {
        return healthMonitor;
    }

    // Stop collector and health monitoring
    public void stop() throws IOException {

        healthMonitor.stop();

        if (collectorServer != null) {
            collectorServer.stop();
        }

        serverExecutor.shutdownNow();
    }
}
