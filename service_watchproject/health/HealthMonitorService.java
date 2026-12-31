package com.example.service_watchproject.health;

import com.example.service_watchproject.app.MonitorConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.List;
import java.util.function.Supplier;

public class HealthMonitorService {
    public record MonitoredApp(String serviceId, String host, int healthPort) {}

    private final HealthChecker checker;
    private final Consumer<HealthCheckResult> onResult;
    private final Map<String, HealthCheckResult> latestResults = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public HealthMonitorService(HealthChecker checker, Consumer<HealthCheckResult> onResult) {
        this.checker = checker;
        this.onResult = onResult;
    }

    public void registerApp(MonitoredApp app) {
        latestResults.putIfAbsent(
                app.serviceId(),
                new HealthCheckResult(app.serviceId(), HealthStatus.UNKNOWN, 0L, "Not checked yet")
        );
        scheduler.scheduleAtFixedRate(() -> {
            HealthCheckResult result = checker.check(app.serviceId(), app.host(), app.healthPort());
            latestResults.put(app.serviceId(), result);
            if (onResult != null) {
                onResult.accept(result);
            }
                }, 0L,
                MonitorConfig.getInt("health.interval.ms", 5000),
                TimeUnit.MILLISECONDS);
    }

    public void startDynamicMonitoring(
            Supplier<List<MonitoredApp>> appSupplier) {

        scheduler.scheduleWithFixedDelay(() -> {

            try {
                List<MonitoredApp> apps = appSupplier.get();

                for (MonitoredApp app : apps) {

                    HealthCheckResult result = checker.check(
                            app.serviceId(),
                            app.host(),
                            app.healthPort()
                    );

                    latestResults.put(app.serviceId(), result);

                    if (onResult != null) {
                        onResult.accept(result);
                    }
                }

            } catch (Exception e) {
                System.err.println(
                        "[HEALTH] Monitoring cycle failed: "
                                + e.getMessage()
                );
            }
            }, 0L,
                MonitorConfig.getInt("health.interval.ms", 5000),
                TimeUnit.MILLISECONDS);
    }


    public HealthCheckResult getLatestResult(String serviceId) {
        return latestResults.get(serviceId);
    }

    public Map<String, HealthCheckResult> getAllLatestResults() {
        return Map.copyOf(latestResults);
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
