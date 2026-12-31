package com.example.service_watchproject.protocol.sdk;

import com.example.service_watchproject.protocol.LogMessage;
import com.example.service_watchproject.protocol.MessageType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class ServiceWatchClient {

    private final String collectorHost;
    private final int collectorPort;
    private final String serviceId;
    private final int timeoutMillis;

    private final Gson gson = new Gson();

    public ServiceWatchClient(String collectorHost,
                              int collectorPort,
                              String serviceId,
                              int timeoutMillis) {
        this.collectorHost = collectorHost;
        this.collectorPort = collectorPort;
        this.serviceId = serviceId;
        this.timeoutMillis = timeoutMillis;
    }

    public boolean sendLog(LogMessage log) {

        String effectiveServiceId =
                (log.serviceId() == null || log.serviceId().isBlank())
                        ? serviceId : log.serviceId();

        String effectiveTimestamp =
                (log.timestamp() == null || log.timestamp().isBlank())
                        ? Instant.now().toString() : log.timestamp();

        JsonObject request = new JsonObject();

        request.addProperty("type", MessageType.LOG.name());
        request.addProperty("serviceId", effectiveServiceId);
        request.addProperty("timestamp", effectiveTimestamp);
        request.addProperty("severity", log.severity().name());
        request.addProperty("message", log.message());

        String jsonLine = gson.toJson(request);

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(collectorHost, collectorPort),
                    timeoutMillis
            );

            socket.setSoTimeout(timeoutMillis);

            try (
                    BufferedWriter out = new BufferedWriter(
                            new OutputStreamWriter(
                                    socket.getOutputStream(),
                                    StandardCharsets.UTF_8));

                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream(),
                                    StandardCharsets.UTF_8))
            ) {

                out.write(jsonLine);
                out.newLine();
                out.flush();

                String reply = in.readLine();

                if (reply == null || reply.isBlank()) {
                    System.err.println("[SDK] No reply from collector.");
                    return false;
                }

                JsonObject response =
                        JsonParser.parseString(reply).getAsJsonObject();

                if (!response.has("type")) {
                    return false;
                }

                String replyType = response.get("type").getAsString();

                if (MessageType.ACK.name().equals(replyType)) {
                    return true;
                }

                System.err.println("[SDK] Collector rejected log: " + reply);
                return false;
            }

        } catch (IOException | JsonParseException |
                 IllegalStateException | UnsupportedOperationException e) {

            System.err.println("[SDK] Log delivery failed: "
                    + e.getMessage());

            return false;
        }
    }
}