package com.example.service_watchproject.dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/servicewatch"
                    + "?connectionTimeZone=UTC"
                    + "&forceConnectionTimeZoneToSession=true";

    private static final String USER = "root";
    private static final String PASSWORD = "MySQL2026!Pass";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }
}
