package com.example.service_watchproject.dal;

import com.example.service_watchproject.model.LogRecord;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.time.LocalDateTime;

public class LogRepository {
    public long save(String serviceId,
                     LocalDateTime eventTimestamp,
                     String severity,
                     String message) throws SQLException {

        String sql = "INSERT INTO logs\n" +
                     "(service_id, event_timestamp, severity, message)\n" +
                     "VALUES (?, ?, ?, ?)\n";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, serviceId);
            ps.setObject(2, eventTimestamp);
            ps.setString(3, severity);
            ps.setString(4, message);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }

            throw new SQLException("No log ID generated");
        }
    }


    public List<LogRecord> getAllLogs() throws SQLException {

        List<LogRecord> logs = new ArrayList<>();

        String sql = "SELECT id, service_id, event_timestamp,received_at, severity, message\n" +
                     "FROM logs\n" +
                     "ORDER BY event_timestamp DESC, id DESC\n";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LogRecord log = new LogRecord(
                        rs.getLong("id"),
                        rs.getString("service_id"),
                        rs.getObject("event_timestamp",
                                java.time.LocalDateTime.class),
                        rs.getObject("received_at",
                                java.time.LocalDateTime.class),
                        rs.getString("severity"),
                        rs.getString("message")
                );

                logs.add(log);
            }
        }

        return logs;
    }



    public List<LogRecord> getFilteredLogs(
            String serviceId,
            String severity,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String searchText) throws SQLException {

        List<LogRecord> logs = new ArrayList<>();

        String sql = "SELECT id, service_id, event_timestamp, " +
                     "received_at, severity, message " +
                     "FROM logs " +
                     "WHERE (? IS NULL OR service_id = ?) " +
                     "AND (? IS NULL OR severity = ?) " +
                     "AND (? IS NULL OR event_timestamp >= ?) " +
                     "AND (? IS NULL OR event_timestamp <= ?) " +
                     "AND (? IS NULL OR message LIKE ?) " +
                     "ORDER BY event_timestamp DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);
            ps.setString(2, serviceId);

            ps.setString(3, severity);
            ps.setString(4, severity);

            ps.setObject(5, startTime);
            ps.setObject(6, startTime);

            ps.setObject(7, endTime);
            ps.setObject(8, endTime);

            String keyword = searchText == null
                             || searchText.trim().isEmpty()
                    ? null : "%" + searchText.trim() + "%";

            ps.setString(9, keyword);
            ps.setString(10, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    logs.add(new LogRecord(
                            rs.getLong("id"),
                            rs.getString("service_id"),
                            rs.getObject("event_timestamp",
                                    LocalDateTime.class),
                            rs.getObject("received_at",
                                    LocalDateTime.class),
                            rs.getString("severity"),
                            rs.getString("message")
                    ));
                }
            }
        }

        return logs;
    }


    public int countBySeverity(String severity) throws SQLException {

        String sql = "SELECT COUNT(*) FROM logs " +
                     "WHERE severity = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, severity);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    public int countFilteredLogs(
            String serviceId,
            String severity,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String searchText) throws SQLException {

        return getFilteredLogs(
                serviceId,
                severity,
                startTime,
                endTime,
                searchText
        ).size();
    }


}
