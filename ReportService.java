package com.devtask.repository;

import com.devtask.exception.DatabaseException;
import com.devtask.model.Assignment;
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
 * Repository layer for the assignment history table.
 * Every time a task is (re)assigned, a new row is inserted here -
 * this preserves a full audit trail even if a task changes hands multiple times.
 */
public class AssignmentRepository {

    public Assignment save(Assignment assignment) {
        String sql = "INSERT INTO assignments (task_id, user_id, assigned_by) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, assignment.getTaskId());
            stmt.setLong(2, assignment.getUserId());
            stmt.setLong(3, assignment.getAssignedBy());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    assignment.setId(keys.getLong(1));
                }
            }
            AppLogger.info(AssignmentRepository.class,
                    "Recorded assignment: task=" + assignment.getTaskId() + " -> user=" + assignment.getUserId());
            return assignment;

        } catch (SQLException e) {
            AppLogger.error(AssignmentRepository.class, "Failed to insert assignment record", e);
            throw new DatabaseException("Could not save assignment", e);
        }
    }

    public List<Assignment> findByTaskId(Long taskId) {
        String sql = "SELECT * FROM assignments WHERE task_id = ? ORDER BY assigned_at DESC";
        List<Assignment> assignments = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    assignments.add(mapRow(rs));
                }
            }
            return assignments;

        } catch (SQLException e) {
            AppLogger.error(AssignmentRepository.class, "Failed to fetch assignments for taskId=" + taskId, e);
            throw new DatabaseException("Could not fetch assignment history", e);
        }
    }

    private Assignment mapRow(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setId(rs.getLong("id"));
        a.setTaskId(rs.getLong("task_id"));
        a.setUserId(rs.getLong("user_id"));
        a.setAssignedBy(rs.getLong("assigned_by"));
        if (rs.getTimestamp("assigned_at") != null) {
            a.setAssignedAt(rs.getTimestamp("assigned_at").toLocalDateTime());
        }
        return a;
    }
}
