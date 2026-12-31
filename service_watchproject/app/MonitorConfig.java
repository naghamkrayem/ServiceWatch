package com.example.service_watchproject.app;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class MonitorConfig {
    private static final Properties properties =
            new Properties();

    static {
        try (FileInputStream input =
                     new FileInputStream("monitor.properties")) {

            properties.load(input);

        } catch (IOException e) {
            System.err.println(
                    "[CONFIG] Using default settings."
            );
        }
    }

    public static String getString(
            String key, String defaultValue) {

        return properties.getProperty(key, defaultValue);
    }

    public static int getInt(
            String key, int defaultValue) {

        return Integer.parseInt(
                properties.getProperty(
                        key, String.valueOf(defaultValue)
                )
        );
    }
}
