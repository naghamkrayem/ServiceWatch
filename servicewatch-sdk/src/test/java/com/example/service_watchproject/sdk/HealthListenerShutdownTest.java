package com.example.service_watchproject.sdk;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class HealthListenerShutdownTest {
    public static void main(String[] args) throws Exception {

        int port = 9997;
        HealthListenerServer server =
                new HealthListenerServer(port, "sales");

        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException e) {
                System.out.println("Server error: " + e.getMessage());
            }
        }, "health-listener-test");

        serverThread.start();

        try {
            // TEST 1: PING/PONG
            System.out.println("=== TEST 1: HEALTH RESPONSE ===");

            String response = null;

            for (int attempt = 0; attempt < 20; attempt++) {
                try (Socket socket = new Socket("localhost", port)) {
                    socket.setSoTimeout(1000);

                    BufferedWriter out = new BufferedWriter(
                            new OutputStreamWriter(
                                    socket.getOutputStream(),
                                    StandardCharsets.UTF_8));

                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream(),
                                    StandardCharsets.UTF_8));

                    out.write("{\"type\":\"PING\"}");
                    out.newLine();
                    out.flush();

                    response = in.readLine();
                    break;

                } catch (ConnectException e) {
                    Thread.sleep(50);
                }
            }

            boolean pongReceived = response != null
                    && response.contains("\"type\":\"PONG\"")
                    && response.contains("\"serviceId\":\"sales\"");

            System.out.println("PONG received: " + pongReceived);

        } finally {
            // TEST 2: CLEAN SHUTDOWN
            System.out.println("\n=== TEST 2: SHUTDOWN ===");

            server.stop();
            serverThread.join(2000);

            System.out.println("Server thread alive: "
                    + serverThread.isAlive());

            // TEST 3: PORT RELEASE
            System.out.println("\n=== TEST 3: PORT RELEASE ===");

            try (ServerSocket check = new ServerSocket(port)) {
                System.out.println("Port released: true");
            } catch (BindException e) {
                System.out.println("Port released: false");
            }
        }
    }
}
