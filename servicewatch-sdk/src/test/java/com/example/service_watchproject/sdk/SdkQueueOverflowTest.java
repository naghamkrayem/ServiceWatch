package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.sdk.*;

public class SdkQueueOverflowTest {
    public static void main(String[] args) {

        ServiceWatchConfig config =
                new ServiceWatchConfig("sales", "localhost", 9999);

        try (ServiceWatchLogger logger =
                     new ServiceWatchLogger(config, false)) {

            int accepted = 0;
            int rejected = 0;

            int capacity = logger.getQueue().getCapacity();

            for (int i = 0; i < capacity + 5; i++) {

                if (logger.info("Overflow test " + i)) {
                    accepted++;
                } else {
                    rejected++;
                }
            }

            System.out.println("Queue capacity: " + capacity);
            System.out.println("Accepted: " + accepted);
            System.out.println("Rejected: " + rejected);
            System.out.println("Dropped count: "
                    + logger.getQueue().getDroppedCount());
        }
    }
}
