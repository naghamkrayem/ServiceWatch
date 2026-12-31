package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.sdk.*;

public class SdkShutdownTest {
    public static void main(String[] args) throws Exception {

        ServiceWatchConfig config =
                new ServiceWatchConfig("sales", "localhost", 9999);

        ServiceWatchLogger logger = new ServiceWatchLogger(config);

        System.out.println("=== SDK SHUTDOWN TEST ===");

        logger.info("Shutdown test message");

        Thread.sleep(300);

        long start = System.nanoTime();

        logger.close();

        long durationMs =
                (System.nanoTime() - start) / 1_000_000;

        boolean acceptedAfterClose =
                logger.info("This message should be rejected");

        boolean senderAlive = Thread.getAllStackTraces()
                .keySet()
                .stream()
                .anyMatch(t ->
                        t.getName().equals("servicewatch-sender-sales")
                                && t.isAlive()
                );

        System.out.println("Close duration: " + durationMs + " ms");
        System.out.println("Accepted after close: " + acceptedAfterClose);
        System.out.println("Sender thread alive: " + senderAlive);
    }
}
