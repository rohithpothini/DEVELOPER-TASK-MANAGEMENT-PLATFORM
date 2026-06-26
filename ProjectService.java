package com.devtask.repository;

import com.devtask.exception.DatabaseException;
import com.devtask.model.Notification;
import com.devtask.util.AppLogger;
import com.devtask.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository layer for notifications.
 * Like ActivityLogRepository, this is written to from the background
 * thread pool when a task is assigned (see com.devtask.concurrency).
 */
public class NotificationRepository {

    public Notification save(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, task_id, message) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, notification.getUserId());
            stmt.setLong(2, notification.getTaskId());
            stmt.setString(3, notification.getMessage());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setId(keys.getLong(1));
                }
            }
            AppLogger.info(NotificationRepository.class,
                    "Notification created for userId=" + notification.getUserId());
            return notification;

        } catch (SQLException e) {
            AppLogger.error(NotificationRepository.class, "Failed to write notification", e);
            throw new DatabaseException("Could not save notification", e);
        }
    }

    public List<Notification> findByUserId(Long userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRow(rs));
                }
            }
            return notifications;

        } catch (SQLException e) {
            AppLogger.error(NotificationRepository.class, "Failed to fetch notifications for userId=" + userId, e);
            throw new DatabaseException("Could not fetch notifications", e);
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getLong("user_id"));
        n.setTaskId(rs.getLong("task_id"));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getBoolean("is_read"));
        if (rs.getTimestamp("created_at") != null) {
            n.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return n;
    }
}
