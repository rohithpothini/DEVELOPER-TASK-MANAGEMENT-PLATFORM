package com.devtask.repository;

import com.devtask.exception.DatabaseException;
import com.devtask.model.ActivityLog;
import com.devtask.util.AppLogger;
import com.devtask.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository layer for activity logs.
 *
 * IMPORTANT (concurrency note): this repository is called from the
 * background thread pool (see com.devtask.concurrency.NotificationTask),
 * NOT from the main request thread. Each call opens its own short-lived
 * JDBC connection (no shared mutable connection state), so it is safe to
 * call concurrently from multiple worker threads without extra locking.
 */
public class ActivityLogRepository {

    public ActivityLog save(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (task_id, project_id, user_id, action_type, message) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setNullableLong(stmt, 1, log.getTaskId());
            setNullableLong(stmt, 2, log.getProjectId());
            setNullableLong(stmt, 3, log.getUserId());
            stmt.setString(4, log.getActionType());
            stmt.setString(5, log.getMessage());
            stmt.executeUpdate();

            AppLogger.info(ActivityLogRepository.class,
                    "Activity log written: " + log.getActionType() + " - " + log.getMessage());
            return log;

        } catch (SQLException e) {
            AppLogger.error(ActivityLogRepository.class, "Failed to write activity log", e);
            throw new DatabaseException("Could not write activity log", e);
        }
    }

    public List<ActivityLog> findByTaskId(Long taskId) {
        String sql = "SELECT * FROM activity_logs WHERE task_id = ? ORDER BY created_at DESC";
        List<ActivityLog> logs = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
            return logs;

        } catch (SQLException e) {
            AppLogger.error(ActivityLogRepository.class, "Failed to fetch logs for taskId=" + taskId, e);
            throw new DatabaseException("Could not fetch activity logs", e);
        }
    }

    public List<ActivityLog> findRecent(int limit) {
        String sql = "SELECT * FROM activity_logs ORDER BY created_at DESC LIMIT ?";
        List<ActivityLog> logs = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
            return logs;

        } catch (SQLException e) {
            AppLogger.error(ActivityLogRepository.class, "Failed to fetch recent activity logs", e);
            throw new DatabaseException("Could not fetch recent activity logs", e);
        }
    }

    private void setNullableLong(PreparedStatement stmt, int index, Long value) throws SQLException {
        if (value != null) {
            stmt.setLong(index, value);
        } else {
            stmt.setNull(index, Types.BIGINT);
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getLong("id"));

        long taskId = rs.getLong("task_id");
        log.setTaskId(rs.wasNull() ? null : taskId);

        long projectId = rs.getLong("project_id");
        log.setProjectId(rs.wasNull() ? null : projectId);

        long userId = rs.getLong("user_id");
        log.setUserId(rs.wasNull() ? null : userId);

        log.setActionType(rs.getString("action_type"));
        log.setMessage(rs.getString("message"));
        if (rs.getTimestamp("created_at") != null) {
            log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return log;
    }
}
