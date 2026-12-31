
package com.example.service_watchproject.app;

import com.example.service_watchproject.dal.ApplicationRepository;
import com.example.service_watchproject.dal.HealthCheckRepository;
import com.example.service_watchproject.dal.LogRepository;
import com.example.service_watchproject.model.ApplicationRecord;
import com.example.service_watchproject.health.HealthMonitorService;

import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;

public class CentralCollectorProcess {

    public static ServiceWatchNode startCollector() throws Exception {
        String host = MonitorConfig.getString(
                "health.default.host", "localhost");

        int collectorPort = MonitorConfig.getInt(
                "collector.port", 9000);

        int salesHealthPort = MonitorConfig.getInt(
                "health.sales.port", 9001);

        int stockHealthPort = MonitorConfig.getInt(
                "health.stock.port", 9002);

        ApplicationRepository appRepo = new ApplicationRepository();
        LogRepository logRepo = new LogRepository();
        HealthCheckRepository healthRepo = new HealthCheckRepository();

        // Register default applications if they do not exist
        ensureRegistered(
                appRepo, "sales", "Sales Desktop App",
                host, salesHealthPort
        );

        ensureRegistered(
                appRepo, "stock", "Stock Desktop App",
                host, stockHealthPort
        );

        DbLogStorageAdapter dbStorage =
                new DbLogStorageAdapter(appRepo, logRepo);

        DbHealthStorageAdapter dbHealth =
                new DbHealthStorageAdapter(healthRepo);

        ServiceWatchNode node = new ServiceWatchNode(
                collectorPort,
                MonitorConfig.getInt("health.timeout.ms", 1500),
                dbStorage,
                result -> {
                    System.out.println("[HEALTH] " + result);
                    dbHealth.record(result);
                }
        );

        System.out.println(
                "[CENTRAL] Listening for LOGs on port "
                        + collectorPort
                        + " and monitoring health..."
        );

        // Load enabled applications from MySQL every cycle
        node.startDynamic(() -> {

            List<HealthMonitorService.MonitoredApp> enabledApps =
                    new ArrayList<>();

            try {

                List<ApplicationRecord> applications =
                        appRepo.getAllApplications();

                for (ApplicationRecord app : applications) {

                    if (app.isMonitoringEnabled()) {

                        enabledApps.add(
                                new HealthMonitorService.MonitoredApp(
                                        app.getServiceId(),
                                        app.getHost(),
                                        app.getHealthPort()
                                )
                        );
                    }
                }

            } catch (SQLException e) {
                throw new RuntimeException(
                        "Failed to load monitored applications", e
                );
            }

            return enabledApps;
        });

        return node;
    }

    private static void ensureRegistered(
            ApplicationRepository appRepo,
            String serviceId,
            String name,
            String host,
            int healthPort
    ) throws Exception {

        if (!appRepo.exists(serviceId)) {
            appRepo.registerApplication(
                    serviceId, name, host, healthPort
            );
        }
    }
}
