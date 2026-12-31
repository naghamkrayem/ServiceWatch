package com.example.service_watchproject.app;

import com.example.service_watchproject.protocol.sdk.BoundedLogQueue;
import com.example.service_watchproject.protocol.sdk.ServiceWatchLogger;
import com.example.service_watchproject.protocol.sdk.ServiceWatchConfig;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SdkTestRunner {
    public static void main(String[] args) throws Exception {
        // 1. Test info / warn / error + newline escaping + single-line JSON
        ServiceWatchConfig config = new ServiceWatchConfig("sales", "localhost", 9090, 5);
        ServiceWatchLogger client = new ServiceWatchLogger(config);

        boolean ok1 = client.info("Order #101 created");
        boolean ok2 = client.warn("Line 1\nLine 2\t\"quoted\"");
        boolean ok3 = client.error("DB timeout\r\nRetry failed");

        if (!ok1 || !ok2 || !ok3 || client.getQueue().size() != 3) {
            throw new AssertionError("Expected 3 queued messages");
        }

        List<String> firstBatch = client.getQueue().drainAll();
        for (String line : firstBatch) {
            if (line.indexOf('\n') >= 0 || line.indexOf('\r') >= 0) {
                throw new AssertionError("JSON message must be single-line: " + line);
            }
            System.out.println("[JSON] " + line);
        }

        // 2. Test bounded capacity & drop counter when full
        ServiceWatchLogger smallQueueClient = new ServiceWatchLogger(
                new ServiceWatchConfig("stock", "localhost", 9090, 3)
        );
        smallQueueClient.info("m1");
        smallQueueClient.info("m2");
        smallQueueClient.info("m3");
        boolean rejected = smallQueueClient.warn("m4-overflow");

        if (rejected || smallQueueClient.getQueue().size() != 3 || smallQueueClient.getQueue().getDroppedCount() != 1) {
            throw new AssertionError("Bounded queue capacity/drop check failed");
        }
        System.out.println("[PASS] Bounded queue capacity enforced (size=3, dropped=1)");

        // 3. Test concurrent producers
        int threads = 8;
        int perThread = 25;
        int totalAttempts = threads * perThread;
        ServiceWatchLogger concurrentClient = new ServiceWatchLogger(
                new ServiceWatchConfig("sales", "localhost", 9090, totalAttempts)
        );

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int workerId = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < perThread; i++) {
                        concurrentClient.info("worker-" + workerId + "-msg-" + i);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        pool.shutdown();

        BoundedLogQueue q = concurrentClient.getQueue();
        if (q.size() + q.getDroppedCount() != totalAttempts) {
            throw new AssertionError("Concurrent count mismatch: queued=" + q.size() + ", dropped=" + q.getDroppedCount());
        }
        System.out.println("[PASS] Concurrent enqueue safe: queued=" + q.size() + ", dropped=" + q.getDroppedCount());
    }
}
