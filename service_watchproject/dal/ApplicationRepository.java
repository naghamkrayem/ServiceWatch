package com.example.service_watchproject.dal;

import com.example.service_watchproject.model.ApplicationRecord;

import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplicationRepository {
    public boolean exists(String serviceId) throws SQLException {

        String sql =
                "SELECT 1 FROM applications WHERE service_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void registerApplication(
            String serviceId,
            String name,
            String host,
            int healthPort) throws SQLException {

        String sql = "INSERT INTO applications " +
                "(service_id, name, host, health_port) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceId);
            ps.setString(2, name);
            ps.setString(3, host);
            ps.setInt(4, healthPort);

            ps.executeUpdate();
        }
    }


    public boolean updateApplication(
            String serviceId,
            String name,
            String host,
            int healthPort) throws SQLException {

        String sql = "UPDATE applications " +
                "SET name = ?, host = ?, health_port = ? " +
                "WHERE service_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, host);
            ps.setInt(3, healthPort);
            ps.setString(4, serviceId);

            return ps.executeUpdate() > 0;
        }
    }


    public boolean setMonitoringEnabled(
            String serviceId,
            boolean enabled) throws SQLException {

        String sql = "UPDATE applications " +
                "SET monitoring_enabled = ? " +
                "WHERE service_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, enabled);
            ps.setString(2, serviceId);

            return ps.executeUpdate() > 0;
        }
    }

    public List<ApplicationRecord> getAllApplications()
            throws SQLException {

        List<ApplicationRecord> applications = new ArrayList<>();

        String sql = "SELECT service_id, name, host, " +
                "health_port, monitoring_enabled " +
                "FROM applications ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ApplicationRecord app = new ApplicationRecord(
                        rs.getString("service_id"),
                        rs.getString("name"),
                        rs.getString("host"),
                        rs.getInt("health_port"),
                        rs.getBoolean("monitoring_enabled")
                );

                applications.add(app);
            }
        }

        return applications;
    }


}
