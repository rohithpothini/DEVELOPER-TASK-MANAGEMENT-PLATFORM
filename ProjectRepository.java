package com.devtask.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a single assignment event:
 * "user X was assigned to task Y by user Z at time T".
 *
 * We keep a full history table (rather than just a column on Task) so the
 * platform can show "assignment history" in reports and so re-assignment
 * doesn't destroy the audit trail.
 */
public class Assignment {

    private Long id;
    private Long taskId;
    private Long userId;
    private Long assignedBy;
    private LocalDateTime assignedAt;

    public Assignment() {
    }

    public Assignment(Long taskId, Long userId, Long assignedBy) {
        this.taskId = taskId;
        this.userId = userId;
        this.assignedBy = assignedBy;
    }

    public Assignment(Long id, Long taskId, Long userId, Long assignedBy, LocalDateTime assignedAt) {
        this.id = id;
        this.taskId = taskId;
        this.userId = userId;
        this.assignedBy = assignedBy;
        this.assignedAt = assignedAt;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(Long assignedBy) {
        this.assignedBy = assignedBy;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
}
