package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.sdk.*;

import java.net.ServerSocket;
import java.net.Socket;

public class SdkSlowCollectorTest {
    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(9998)) {

            Thread mockCollector = new Thread(() -> {
                try (Socket client = server.accept()) {
                    System.out.println("Mock collector connected.");

                    // Simulate a collector that does not respond
                    Thread.sleep(4000);

                } catch (Exception e) {
                    System.out.println("Mock server stopped.");
                }
            });

            mockCollector.start();

            ServiceWatchConfig config =
                    new ServiceWatchConfig(
                            "sales", "localhost", 9998
                    );

            try (ServiceWatchLogger logger =
                         new ServiceWatchLogger(config)) {

                long start = System.nanoTime();

                boolean queued = logger.info("Slow collector test");

                long elapsed =
                        (System.nanoTime() - start) / 1_000_000;

                System.out.println("Log queued: " + queued);
                System.out.println("Logging duration: " + elapsed + " ms");

                Thread.sleep(2500);

                System.out.println("Application still responsive.");
                System.out.println("ACK count: " + logger.getAckCount());
            }

            mockCollector.join();
        }
    }
}
