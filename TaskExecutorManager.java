package com.devtask.repository;

import com.devtask.exception.DatabaseException;
import com.devtask.model.Project;
import com.devtask.util.AppLogger;
import com.devtask.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository layer for Project persistence and project-member relationships.
 */
public class ProjectRepository {

    public Project save(Project project) {
        String sql = "INSERT INTO projects (name, description, owner_id) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setLong(3, project.getOwnerId());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    project.setId(keys.getLong(1));
                }
            }
            AppLogger.info(ProjectRepository.class, "Inserted project id=" + project.getId());
            return project;

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to insert project: " + project.getName(), e);
            throw new DatabaseException("Could not save project " + project.getName(), e);
        }
    }

    public void update(Project project) {
        String sql = "UPDATE projects SET name = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setLong(3, project.getId());
            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new DatabaseException("No project found to update with id " + project.getId(), null);
            }
            AppLogger.info(ProjectRepository.class, "Updated project id=" + project.getId());

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to update project id=" + project.getId(), e);
            throw new DatabaseException("Could not update project " + project.getId(), e);
        }
    }

    public Optional<Project> findById(Long id) {
        String sql = "SELECT * FROM projects WHERE id = ?";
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
            AppLogger.error(ProjectRepository.class, "Failed to find project id=" + id, e);
            throw new DatabaseException("Could not fetch project " + id, e);
        }
    }

    public List<Project> findAll() {
        String sql = "SELECT * FROM projects ORDER BY id";
        List<Project> projects = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                projects.add(mapRow(rs));
            }
            return projects;

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to fetch all projects", e);
            throw new DatabaseException("Could not fetch project list", e);
        }
    }

    /** Returns all projects where the given user is either the owner or a member. */
    public List<Project> findByMemberUserId(Long userId) {
        String sql = "SELECT DISTINCT p.* FROM projects p " +
                "LEFT JOIN project_members pm ON p.id = pm.project_id " +
                "WHERE p.owner_id = ? OR pm.user_id = ? ORDER BY p.id";
        List<Project> projects = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapRow(rs));
                }
            }
            return projects;

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to fetch projects for userId=" + userId, e);
            throw new DatabaseException("Could not fetch projects for user " + userId, e);
        }
    }

    public void addMember(Long projectId, Long userId) {
        String sql = "INSERT IGNORE INTO project_members (project_id, user_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, projectId);
            stmt.setLong(2, userId);
            stmt.executeUpdate();
            AppLogger.info(ProjectRepository.class,
                    "Added user " + userId + " to project " + projectId);

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class,
                    "Failed to add member userId=" + userId + " to projectId=" + projectId, e);
            throw new DatabaseException("Could not add member to project", e);
        }
    }

    /** Returns the user IDs of all members of a project (excluding owner unless they were added explicitly). */
    public List<Long> findMemberIds(Long projectId) {
        String sql = "SELECT user_id FROM project_members WHERE project_id = ?";
        List<Long> ids = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, projectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("user_id"));
                }
            }
            return ids;

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to fetch members for projectId=" + projectId, e);
            throw new DatabaseException("Could not fetch project members", e);
        }
    }

    public boolean isMember(Long projectId, Long userId) {
        String sql = "SELECT 1 FROM projects WHERE id = ? AND owner_id = ? " +
                "UNION SELECT 1 FROM project_members WHERE project_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, projectId);
            stmt.setLong(2, userId);
            stmt.setLong(3, projectId);
            stmt.setLong(4, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            AppLogger.error(ProjectRepository.class, "Failed to check membership", e);
            throw new DatabaseException("Could not check project membership", e);
        }
    }

    private Project mapRow(ResultSet rs) throws SQLException {
        Project project = new Project();
        project.setId(rs.getLong("id"));
        project.setName(rs.getString("name"));
        project.setDescription(rs.getString("description"));
        project.setOwnerId(rs.getLong("owner_id"));
        if (rs.getTimestamp("created_at") != null) {
            project.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            project.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return project;
    }
}
