package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.sdk.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.Instant;

public class SdkSerializationAndQueueTest {
    public static void main(String[] args) {

        // TEST 1: JSON escaping
        System.out.println("=== TEST 1: JSON ===");

        String json = ServiceWatchLogger.formatSingleLineJsonLog(
                "sales",
                Instant.now().toString(),
                "INFO",
                "Test \"quotes\" and\nnew line"
        );

        System.out.println(json);

        boolean singleLine = !json.contains("\n");
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();

        boolean messageCorrect = parsed.get("message")
                .getAsString()
                .equals("Test \"quotes\" and\nnew line");

        System.out.println("Single line: " + singleLine);
        System.out.println("Message preserved: " + messageCorrect);

        // TEST 2: Timestamp
        System.out.println("\n=== TEST 2: TIMESTAMP ===");

        String timestamp = parsed.get("timestamp").getAsString();

        boolean timestampValid;
        try {
            Instant.parse(timestamp);
            timestampValid = true;
        } catch (Exception e) {
            timestampValid = false;
        }

        System.out.println("Valid timestamp: " + timestampValid);

        // TEST 3: Queue capacity
        System.out.println("\n=== TEST 3: QUEUE ===");

        BoundedLogQueue queue = new BoundedLogQueue(2);

        System.out.println("First: " + queue.offer("Log 1"));
        System.out.println("Second: " + queue.offer("Log 2"));
        System.out.println("Third: " + queue.offer("Log 3"));

        System.out.println("Queue size: " + queue.size());
        System.out.println("Dropped: " + queue.getDroppedCount());
    }
}
