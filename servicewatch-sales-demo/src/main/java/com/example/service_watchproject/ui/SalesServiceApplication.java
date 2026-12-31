package com.example.service_watchproject.ui;

import com.example.service_watchproject.sdk.HealthListenerServer;
import com.example.service_watchproject.protocol.sdk.ServiceWatchConfig;
import com.example.service_watchproject.protocol.sdk.ServiceWatchLogger;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class SalesServiceApplication extends Application{
    private ServiceWatchLogger logger;
    private HealthListenerServer healthServer;
    private Thread healthThread;
    private TextArea activityLog;

    @Override
    public void start(Stage stage) throws Exception {

        logger = new ServiceWatchLogger(
                new ServiceWatchConfig("sales", "localhost", 9000)
        );

        healthServer = new HealthListenerServer(9001, "sales");

        healthThread = new Thread(() -> {
            try {
                healthServer.start();
            } catch (IOException e) {
                System.err.println("Health listener: " + e.getMessage());
            }
        }, "sales-health-listener");

        healthThread.setDaemon(true);
        healthThread.start();

        Label title = new Label("Sales Service");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "ServiceWatch SDK | Collector: localhost:9000"
        );

        Button infoButton = new Button("Generate INFO");
        Button warnButton = new Button("Generate WARNING");
        Button errorButton = new Button("Generate ERROR");

        activityLog = new TextArea();
        activityLog.setEditable(false);
        activityLog.setPrefHeight(220);

        infoButton.setMaxWidth(Double.MAX_VALUE);
        warnButton.setMaxWidth(Double.MAX_VALUE);
        errorButton.setMaxWidth(Double.MAX_VALUE);

        infoButton.setOnAction(e ->
                logEvent("INFO", "New sale completed successfully")
        );

        warnButton.setOnAction(e ->
                logEvent("WARN", "Sales transaction processing delayed")
        );

        errorButton.setOnAction(e ->
                logEvent("ERROR", "Sales payment processing failed")
        );

        VBox root = new VBox(
                12,
                title,
                subtitle,
                infoButton,
                warnButton,
                errorButton,
                new Label("Activity Log"),
                activityLog
        );

        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 440, 450));
        stage.setTitle("ServiceWatch | Sales");
        stage.show();
    }

    private void logEvent(String severity, String message) {

        boolean queued = switch (severity) {
            case "INFO" -> logger.info(message);
            case "WARN" -> logger.warn(message);
            case "ERROR" -> logger.error(message);
            default -> false;
        };

        activityLog.appendText(
                severity + " | " + message
                        + " | " + (queued ? "Queued" : "Rejected")
                        + "\n"
        );
    }

    @Override
    public void stop() throws Exception {
        if (logger != null) {
            logger.close();
        }
        if (healthServer != null) {
            healthServer.stop();
        }
        if (healthThread != null) {
            healthThread.join(1000);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
