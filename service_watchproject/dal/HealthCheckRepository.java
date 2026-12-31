package com.example.service_watchproject.dal;

import com.example.service_watchproject.model.HealthCheckRecord;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class HealthCheckRepository {
    public void saveHealthCheck(
            String serviceId,
            LocalDateTime checkedAt,
            String status,
            Integer responseTimeMs,
            String failureReason) throws SQLException {

        String sql = "INSERT INTO health_checks " +
                "(service_id, checked_at, status, " +
                "response_time_ms, failure_reason) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);
            ps.setObject(2, checkedAt);
            ps.setString(3, status);

            if (responseTimeMs != null) {
                ps.setInt(4, responseTimeMs);
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }

            ps.setString(5, failureReason);

            ps.executeUpdate();
        }
    }


    public List<HealthCheckRecord> getHealthHistory(
            String serviceId) throws SQLException {

        List<HealthCheckRecord> history = new ArrayList<>();

        String sql = "SELECT id, service_id, checked_at, status, " +
                "response_time_ms, failure_reason " +
                "FROM health_checks " +
                "WHERE service_id = ? " +
                "ORDER BY checked_at DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Integer responseTime =
                            (Integer) rs.getObject("response_time_ms");

                    HealthCheckRecord record = new HealthCheckRecord(
                            rs.getLong("id"),
                            rs.getString("service_id"),
                            rs.getObject("checked_at",
                                    LocalDateTime.class),
                            rs.getString("status"),
                            responseTime,
                            rs.getString("failure_reason")
                    );

                    history.add(record);
                }
            }
        }

        return history;
    }


    public HealthCheckRecord getLatestHealthCheck(
            String serviceId) throws SQLException {

        String sql = "SELECT id, service_id, checked_at, status, " +
                "response_time_ms, failure_reason " +
                "FROM health_checks " +
                "WHERE service_id = ? " +
                "ORDER BY checked_at DESC, id DESC " +
                "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new HealthCheckRecord(
                            rs.getLong("id"),
                            rs.getString("service_id"),
                            rs.getObject("checked_at",
                                    LocalDateTime.class),
                            rs.getString("status"),
                            (Integer) rs.getObject("response_time_ms"),
                            rs.getString("failure_reason")
                    );
                }
            }
        }

        return null;
    }


}
