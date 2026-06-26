package com.devtask.model;

import java.time.LocalDateTime;

/**
 * Domain model representing one entry in the activity log.
 * These rows are written by the background thread pool
 * (see com.devtask.concurrency) so that logging never blocks
 * the main request thread.
 */
public class ActivityLog {

    private Long id;
    private Long taskId;
    private Long projectId;
    private Long userId;
    private String actionType; // TASK_CREATED, STATUS_CHANGED, ASSIGNMENT_UPDATED
    private String message;
    private LocalDateTime createdAt;

    public ActivityLog() {
    }

    public ActivityLog(Long taskId, Long projectId, Long userId, String actionType, String message) {
        this.taskId = taskId;
        this.projectId = projectId;
        this.userId = userId;
        this.actionType = actionType;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ActivityLog{action='" + actionType + "', message='" + message + "'}";
    }
}
