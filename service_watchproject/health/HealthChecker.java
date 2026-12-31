package com.example.service_watchproject.health;


import com.example.service_watchproject.protocol.MessageType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HealthChecker {
    private final int timeoutMillis;

    public HealthChecker(int timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }

    public HealthCheckResult check(String serviceId, String host, int port) {
        long start = System.currentTimeMillis();

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMillis);
            socket.setSoTimeout(timeoutMillis);

            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            out.write("{\"type\":\"PING\"}");
            out.newLine();
            out.flush();

            String reply = in.readLine();
            long elapsed = System.currentTimeMillis() - start;

            if (reply == null || reply.isBlank()) {
                return new HealthCheckResult(serviceId, HealthStatus.DOWN, elapsed, "Empty response");
            }

            String type = extractJsonString(reply, "type");
            String replyServiceId = extractJsonString(reply, "serviceId");

            if (!MessageType.PONG.name().equals(type)) {
                return new HealthCheckResult(serviceId, HealthStatus.DOWN, elapsed, "Expected PONG");
            }
            if (!serviceId.equals(replyServiceId)) {
                return new HealthCheckResult(serviceId, HealthStatus.DOWN, elapsed, "Service ID mismatch");
            }

            return new HealthCheckResult(serviceId, HealthStatus.UP, elapsed, "OK");

        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return new HealthCheckResult(serviceId, HealthStatus.DOWN, elapsed, reason);
        }
    }

    private String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return null;
        }
        return m.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}
