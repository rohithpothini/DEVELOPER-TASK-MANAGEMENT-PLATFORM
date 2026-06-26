package com.devtask.controller;

import com.devtask.model.ActivityLog;
import com.devtask.model.Assignment;
import com.devtask.model.Notification;
import com.devtask.model.Project;
import com.devtask.model.Task;
import com.devtask.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts domain model objects into LinkedHashMap representations that
 * JsonUtil can serialize. Keeping this conversion explicit (rather than
 * using reflection) is intentional: it's easy to read, easy to control
 * exactly which fields are exposed over the API (e.g. never the password
 * hash), and easy to explain in an interview.
 */
public final class ModelMapper {

    private ModelMapper() {
    }

    public static Map<String, Object> toMap(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        map.put("fullName", user.getFullName());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }

    public static Map<String, Object> toMap(Project project) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", project.getId());
        map.put("name", project.getName());
        map.put("description", project.getDescription());
        map.put("ownerId", project.getOwnerId());
        map.put("createdAt", project.getCreatedAt());
        map.put("updatedAt", project.getUpdatedAt());
        return map;
    }

    public static Map<String, Object> toMap(Task task) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", task.getId());
        map.put("projectId", task.getProjectId());
        map.put("title", task.getTitle());
        map.put("description", task.getDescription());
        map.put("status", task.getStatus().name());
        map.put("statusLabel", task.getStatus().displayName());
        map.put("createdBy", task.getCreatedBy());
        map.put("assignedTo", task.getAssignedTo());
        map.put("createdAt", task.getCreatedAt());
        map.put("updatedAt", task.getUpdatedAt());
        return map;
    }

    public static Map<String, Object> toMap(Assignment a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("taskId", a.getTaskId());
        map.put("userId", a.getUserId());
        map.put("assignedBy", a.getAssignedBy());
        map.put("assignedAt", a.getAssignedAt());
        return map;
    }

    public static Map<String, Object> toMap(ActivityLog log) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", log.getId());
        map.put("taskId", log.getTaskId());
        map.put("projectId", log.getProjectId());
        map.put("userId", log.getUserId());
        map.put("actionType", log.getActionType());
        map.put("message", log.getMessage());
        map.put("createdAt", log.getCreatedAt());
        return map;
    }

    public static Map<String, Object> toMap(Notification n) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", n.getId());
        map.put("userId", n.getUserId());
        map.put("taskId", n.getTaskId());
        map.put("message", n.getMessage());
        map.put("read", n.isRead());
        map.put("createdAt", n.getCreatedAt());
        return map;
    }

    public static List<Map<String, Object>> usersToList(List<User> users) {
        return users.stream().map(ModelMapper::toMap).toList();
    }

    public static List<Map<String, Object>> projectsToList(List<Project> projects) {
        return projects.stream().map(ModelMapper::toMap).toList();
    }

    public static List<Map<String, Object>> tasksToList(List<Task> tasks) {
        return tasks.stream().map(ModelMapper::toMap).toList();
    }

    public static List<Map<String, Object>> assignmentsToList(List<Assignment> assignments) {
        return assignments.stream().map(ModelMapper::toMap).toList();
    }

    public static List<Map<String, Object>> logsToList(List<ActivityLog> logs) {
        return logs.stream().map(ModelMapper::toMap).toList();
    }
}
