package com.devtask.repository;

import com.devtask.exception.DatabaseException;
import com.devtask.model.Task;
import com.devtask.model.TaskStatus;
import com.devtask.util.AppLogger;
import com.devtask.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository layer for Task persistence, including the aggregate SQL
 * queries used to power the Reports feature (tasks-per-user, status summary,
 * completion statistics). Doing the aggregation in SQL (GROUP BY / COUNT)
 * instead of in Java is more efficient and is the realistic way this would
 * be built in production.
 */
public class TaskRepository {

    public Task save(Task task) {
        String sql = "INSERT INTO tasks (project_id, title, description, status, created_by, assigned_to) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, task.getProjectId());
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            stmt.setString(4, task.getStatus().name());
            stmt.setLong(5, task.getCreatedBy());
            if (task.getAssignedTo() != null) {
                stmt.setLong(6, task.getAssignedTo());
            } else {
                stmt.setNull(6, java.sql.Types.BIGINT);
            }
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getLong(1));
                }
            }
            AppLogger.info(TaskRepository.class, "Inserted task id=" + task.getId());
            return task;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to insert task: " + task.getTitle(), e);
            throw new DatabaseException("Could not save task " + task.getTitle(), e);
        }
    }

    public void updateStatus(Long taskId, TaskStatus newStatus) {
        String sql = "UPDATE tasks SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setLong(2, taskId);
            stmt.executeUpdate();
            AppLogger.info(TaskRepository.class,
                    "Updated task id=" + taskId + " to status=" + newStatus);

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to update status for task id=" + taskId, e);
            throw new DatabaseException("Could not update status for task " + taskId, e);
        }
    }

    public void updateAssignee(Long taskId, Long userId) {
        String sql = "UPDATE tasks SET assigned_to = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, taskId);
            stmt.executeUpdate();
            AppLogger.info(TaskRepository.class,
                    "Assigned task id=" + taskId + " to userId=" + userId);

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to assign task id=" + taskId, e);
            throw new DatabaseException("Could not assign task " + taskId, e);
        }
    }

    public Optional<Task> findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to find task id=" + id, e);
            throw new DatabaseException("Could not fetch task " + id, e);
        }
    }

    public List<Task> findByProjectId(Long projectId) {
        String sql = "SELECT * FROM tasks WHERE project_id = ? ORDER BY id";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, projectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapRow(rs));
                }
            }
            return tasks;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to fetch tasks for projectId=" + projectId, e);
            throw new DatabaseException("Could not fetch tasks for project " + projectId, e);
        }
    }

    public List<Task> findByAssignedUser(Long userId) {
        String sql = "SELECT * FROM tasks WHERE assigned_to = ? ORDER BY id";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapRow(rs));
                }
            }
            return tasks;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to fetch tasks for userId=" + userId, e);
            throw new DatabaseException("Could not fetch tasks for user " + userId, e);
        }
    }

    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks ORDER BY id";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
            return tasks;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to fetch all tasks", e);
            throw new DatabaseException("Could not fetch task list", e);
        }
    }

    // ---------------------------------------------------------------
    // Reporting queries - aggregate SQL (GROUP BY / COUNT)
    // ---------------------------------------------------------------

    /** Report: number of tasks assigned to each user (by username). */
    public Map<String, Integer> countTasksPerUser() {
        String sql = "SELECT u.username, COUNT(t.id) AS task_count " +
                "FROM users u LEFT JOIN tasks t ON u.id = t.assigned_to " +
                "GROUP BY u.id, u.username ORDER BY task_count DESC";
        Map<String, Integer> result = new LinkedHashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getString("username"), rs.getInt("task_count"));
            }
            return result;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to compute tasks-per-user report", e);
            throw new DatabaseException("Could not generate tasks-per-user report", e);
        }
    }

    /** Report: count of tasks grouped by status (To Do / In Progress / Completed). */
    public Map<String, Integer> countByStatus() {
        String sql = "SELECT status, COUNT(*) AS cnt FROM tasks GROUP BY status";
        Map<String, Integer> result = new LinkedHashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getString("status"), rs.getInt("cnt"));
            }
            return result;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to compute status summary report", e);
            throw new DatabaseException("Could not generate status summary report", e);
        }
    }

    /** Report: overall completion percentage across all tasks. */
    public double calculateCompletionRate() {
        String sql = "SELECT " +
                "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, " +
                "COUNT(*) AS total FROM tasks";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                int total = rs.getInt("total");
                int completed = rs.getInt("completed");
                if (total == 0) {
                    return 0.0;
                }
                return (completed * 100.0) / total;
            }
            return 0.0;

        } catch (SQLException e) {
            AppLogger.error(TaskRepository.class, "Failed to compute completion rate", e);
            throw new DatabaseException("Could not generate completion statistics", e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getLong("id"));
        task.setProjectId(rs.getLong("project_id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setStatus(TaskStatus.valueOf(rs.getString("status")));
        task.setCreatedBy(rs.getLong("created_by"));

        long assignedTo = rs.getLong("assigned_to");
        task.setAssignedTo(rs.wasNull() ? null : assignedTo);

        if (rs.getTimestamp("created_at") != null) {
            task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            task.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return task;
    }
}
