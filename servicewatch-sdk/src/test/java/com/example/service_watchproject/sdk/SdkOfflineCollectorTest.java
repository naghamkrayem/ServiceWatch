package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.sdk.ServiceWatchConfig;
import com.example.service_watchproject.protocol.sdk.ServiceWatchLogger;

public class SdkOfflineCollectorTest {
    public static void main(String[] args) throws Exception {

        System.out.println("=== OFFLINE COLLECTOR TEST ===");

        ServiceWatchConfig config =
                new ServiceWatchConfig(
                        "sales",
                        "localhost",
                        9999
                );

        try (ServiceWatchLogger logger = new ServiceWatchLogger(config)) {

            long start = System.nanoTime();

            boolean accepted = logger.info(
                    "Testing SDK while collector is offline"
            );

            long elapsedMs =
                    (System.nanoTime() - start) / 1_000_000;

            System.out.println("Log queued: " + accepted);
            System.out.println("Logging call duration: " + elapsedMs + " ms");

            Thread.sleep(1500);

            System.out.println("Application still responsive.");
            System.out.println("ACK count: " + logger.getAckCount());
        }
    }
}
