package com.example.service_watchproject.sdk;

import com.example.service_watchproject.protocol.MessageType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class HealthListenerServer {

    private final int port;
    private final String serviceId;
    private final Gson gson = new Gson();

    private final ExecutorService pool =
            Executors.newCachedThreadPool();

    private volatile boolean running = true;
    private volatile ServerSocket serverSocket;

    private final Set<Socket> activeClients =
            ConcurrentHashMap.newKeySet();

    public HealthListenerServer(int port, String serviceId) {
        this.port = port;
        this.serviceId = serviceId;
    }

    public void start() throws IOException {

        serverSocket = new ServerSocket(port);

        while (running) {
            try {
                Socket client = serverSocket.accept();
                activeClients.add(client);

                if (!running) {
                    activeClients.remove(client);
                    client.close();
                    break;
                }

                try {
                    pool.submit(() -> handleClient(client));
                } catch (java.util.concurrent.RejectedExecutionException e) {
                    activeClients.remove(client);
                    client.close();
                }

            } catch (IOException e) {
                if (running) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void handleClient(Socket socket) {

        try (
                Socket s = socket;

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(
                                s.getInputStream(),
                                StandardCharsets.UTF_8));

                BufferedWriter out = new BufferedWriter(
                        new OutputStreamWriter(
                                s.getOutputStream(),
                                StandardCharsets.UTF_8))
        ) {

            String line = in.readLine();

            if (line == null || line.isBlank()) {
                writeError(out, "Empty health check request");
                return;
            }

            try {

                JsonObject request =
                        JsonParser.parseString(line).getAsJsonObject();

                if (request.has("type")
                        && request.get("type").isJsonPrimitive()
                        && MessageType.PING.name().equals(
                        request.get("type").getAsString())) {

                    JsonObject response = new JsonObject();

                    response.addProperty("type", MessageType.PONG.name());
                    response.addProperty("serviceId", serviceId);

                    writeReply(out, response);

                } else {
                    writeError(out, "Expected PING");
                }

            } catch (JsonParseException | IllegalStateException e) {
                writeError(out, "Invalid JSON");
            }

        } catch (IOException e) {
            if (running) {
                System.err.println("[HEALTH] " + e.getMessage());
            }
        }
        finally {
            activeClients.remove(socket);
        }
    }

    private void writeReply(BufferedWriter out,
                            JsonObject response) throws IOException {

        out.write(gson.toJson(response));
        out.newLine();
        out.flush();
    }

    private void writeError(BufferedWriter out,
                            String message) throws IOException {

        JsonObject response = new JsonObject();

        response.addProperty("type", MessageType.ERROR.name());
        response.addProperty("message", message);

        writeReply(out, response);
    }

    public void stop() throws IOException {

        running = false;

        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }

        for (Socket client : activeClients) {
            try {
                client.close();
            } catch (IOException ignored) {
            }
        }

        pool.shutdownNow();

        try {
            pool.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("[HEALTH] Listener stopped.");
    }
}