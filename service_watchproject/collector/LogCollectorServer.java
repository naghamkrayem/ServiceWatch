package com.example.service_watchproject.collector;


import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogCollectorServer {
    private final int port;
    private final LogStorage storage;
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public LogCollectorServer(int port, LogStorage storage) {
        this.port = port;
        this.storage = storage;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        while (running) {
            try {
                Socket client = serverSocket.accept();
                workers.submit(new ClientHandler(client, storage));
            } catch (IOException e) {
                if (running) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void stop() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        workers.shutdownNow();
    }

    public interface LogStorage {
        boolean isServiceRegistered(String serviceId);
        void saveLog(String serviceId, String timestamp, String severity, String message) throws Exception;
    }
}
