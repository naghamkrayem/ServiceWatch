package com.example.service_watchproject.protocol.sdk;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class ServiceWatchLogger implements AutoCloseable {
    private final ServiceWatchConfig config;
    private final BoundedLogQueue queue;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicLong ackCount = new AtomicLong(0);
    private final AtomicLong errorResponseCount = new AtomicLong(0);
    private final AtomicLong sendFailureCount = new AtomicLong(0);
    private final Thread consumerThread;

    private volatile Socket socket;
    private BufferedWriter writer;
    private BufferedReader reader;

    public ServiceWatchLogger(ServiceWatchConfig config) {
        this(config, true);
    }

    public ServiceWatchLogger(ServiceWatchConfig config, boolean startConsumer) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.queue = new BoundedLogQueue(config.getQueueCapacity());

        if (startConsumer) {
            this.consumerThread = new Thread(this::runConsumerLoop, "servicewatch-sender-" + this.config.getServiceId());
            this.consumerThread.setDaemon(true);
            this.consumerThread.start();
        } else {
            this.consumerThread = null;
        }
    }

    public boolean info(String message) {
        return log("INFO", message);
    }

    public boolean warn(String message) {
        return log("WARN", message);
    }

    public boolean error(String message) {
        return log("ERROR", message);
    }

    public boolean log(String severity, String message) {
        if (!running.get()) {
            return false;
        }
        if (severity == null || severity.isBlank()) {
            throw new IllegalArgumentException("severity must not be null or blank");
        }
        String safeMessage = message == null ? "" : message;
        String jsonLine = formatSingleLineJsonLog(
                config.getServiceId(),
                Instant.now().toString(),
                severity.trim().toUpperCase(),
                safeMessage
        );
        boolean accepted = queue.offer(jsonLine);

        if (!accepted) {
            System.err.println("[SDK] Queue full. Log dropped.");
        }

        return accepted;
    }

    private void runConsumerLoop() {
        while (running.get() || queue.size() > 0) {
            try {
                String line = queue.poll(200, TimeUnit.MILLISECONDS);
                if (line == null) {
                    continue;
                }

                boolean sent = sendWithRetry(line);
                if (!sent) {
                    sendFailureCount.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        closeConnectionQuietly();
    }

    private boolean sendWithRetry(String jsonLine) throws InterruptedException {
        while (running.get()) {
            try {
                ensureConnected();
                writer.write(jsonLine);
                writer.newLine();
                writer.flush();

                String response = reader.readLine();
                // ClientHandler closes the connection after each single message
                closeConnectionQuietly();

                if (response == null) {
                    System.err.println("[SDK] Collector closed connection without response on "
                            + config.getCollectorHost() + ":" + config.getCollectorPort());
                    sleepBeforeReconnect();
                    continue;
                }

                try {
                    JsonObject reply =
                            JsonParser.parseString(response).getAsJsonObject();

                    String type = reply.get("type").getAsString();

                    if ("ACK".equals(type)) {
                        ackCount.incrementAndGet();
                        return true;
                    }

                    if ("ERROR".equals(type)) {
                        errorResponseCount.incrementAndGet();

                        System.err.println(
                                "[SDK] Collector returned ERROR: " + response
                        );
                        return false;
                    }

                } catch (JsonParseException | IllegalStateException |
                         UnsupportedOperationException | NullPointerException e) {

                    System.err.println("[SDK] Invalid collector response.");
                }

                return false;

            } catch (SocketTimeoutException e) {
                System.err.println("[SDK] Read timeout on "
                        + config.getCollectorHost() + ":" + config.getCollectorPort());
                closeConnectionQuietly();
                sleepBeforeReconnect();
            } catch (IOException e) {
                System.err.println("[SDK] IO error on "
                        + config.getCollectorHost() + ":" + config.getCollectorPort()
                        + " -> " + e.getMessage());
                closeConnectionQuietly();
                sleepBeforeReconnect();
            }
        }
        return false;
    }

    private void ensureConnected() throws IOException {
        if (socket != null && socket.isConnected() && !socket.isClosed() && writer != null && reader != null) {
            return;
        }
        closeConnectionQuietly();

        Socket newSocket = new Socket();
        this.socket = newSocket;

        if (!running.get()) {
            newSocket.close();
            throw new IOException("SDK is shutting down.");
        }
        newSocket.connect(
                new InetSocketAddress(config.getCollectorHost(), config.getCollectorPort()),
                config.getConnectTimeoutMs()
        );
        newSocket.setSoTimeout(config.getReadTimeoutMs());

        this.socket = newSocket;
        this.writer = new BufferedWriter(
                new OutputStreamWriter(newSocket.getOutputStream(), StandardCharsets.UTF_8)
        );
        this.reader = new BufferedReader(
                new InputStreamReader(newSocket.getInputStream(), StandardCharsets.UTF_8)
        );
    }

    private void sleepBeforeReconnect() throws InterruptedException {
        if (running.get() && config.getReconnectDelayMs() > 0) {
            Thread.sleep(config.getReconnectDelayMs());
        }
    }

    private void closeConnectionQuietly() {
        try {
            if (writer != null) writer.close();
        } catch (IOException ignored) {
        }
        try {
            if (reader != null) reader.close();
        } catch (IOException ignored) {
        }
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        writer = null;
        reader = null;
        socket = null;
    }

    @Override
    public void close() {

        if (!running.getAndSet(false)) {
            return;
        }

        Socket activeSocket = socket;

        if (activeSocket != null) {
            try {
                activeSocket.close();
            } catch (IOException ignored) {
            }
        }

        if (consumerThread != null) {

            consumerThread.interrupt();

            try {
                consumerThread.join(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        int discarded = queue.drainAll().size();

        System.out.println("[SDK] Unsent queued logs: " + discarded);
        System.out.println("[SDK] Logger stopped.");
    }

    public static String formatSingleLineJsonLog(
            String serviceId,
            String timestamp,
            String severity,
            String message) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "LOG");
        json.addProperty("serviceId", serviceId);
        json.addProperty("timestamp", timestamp);
        json.addProperty("severity", severity);
        json.addProperty("message", message);

        return new Gson().toJson(json);
    }

    public static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public ServiceWatchConfig getConfig() {
        return config;
    }

    public BoundedLogQueue getQueue() {
        return queue;
    }

    public long getAckCount() {
        return ackCount.get();
    }

    public long getErrorResponseCount() {
        return errorResponseCount.get();
    }

    public long getSendFailureCount() {
        return sendFailureCount.get();
    }
}