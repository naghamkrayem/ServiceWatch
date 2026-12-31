package com.example.service_watchproject.collector;

import com.example.service_watchproject.protocol.LogSeverity;
import com.example.service_watchproject.protocol.MessageType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final LogCollectorServer.LogStorage storage;

    public ClientHandler(Socket socket, LogCollectorServer.LogStorage storage) {
        this.socket = socket;
        this.storage = storage;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8))) {

            try {
                String line = in.readLine();
                if (line == null || line.isBlank()) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Empty log message\"}");
                    return;
                }

                String type = extractJsonString(line, "type");
                String serviceId = extractJsonString(line, "serviceId");
                String timestamp = extractJsonString(line, "timestamp");
                String severityStr = extractJsonString(line, "severity");
                String message = extractJsonString(line, "message");

                if (!MessageType.LOG.name().equals(type)) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Invalid or missing type\"}");
                    return;
                }
                if (serviceId == null || serviceId.isBlank() || !storage.isServiceRegistered(serviceId)) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Unregistered or missing serviceId\"}");
                    return;
                }
                if (timestamp == null || timestamp.isBlank()) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Missing timestamp\"}");
                    return;
                }

                LogSeverity severity;
                try {
                    severity = LogSeverity.valueOf(severityStr);
                } catch (Exception e) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Invalid severity\"}");
                    return;
                }

                if (message == null) {
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"Missing message\"}");
                    return;
                }

                storage.saveLog(serviceId, timestamp, severity.name(), message);
                sendLine(out, "{\"type\":\"ACK\"}");

            } catch (Exception e) {
                try {
                    String errMsg = e.getMessage() == null ? "Server error" : e.getMessage();
                    sendLine(out, "{\"type\":\"ERROR\",\"message\":\"" + escapeJson(errMsg) + "\"}");
                } catch (IOException ignored) {
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void sendLine(BufferedWriter out, String json) throws IOException {
        out.write(json);
        out.newLine();
        out.flush();
    }

    private String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return null;
        }
        return unescapeJson(m.group(1));
    }

    private String unescapeJson(String s) {
        return s.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}