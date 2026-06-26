package com.devtask.model;

/**
 * Represents the lifecycle status of a Task.
 *
 * Business rule (enforced in TaskService, not here):
 *   COMPLETED -> TO_DO is NOT allowed (no skipping backwards to the start).
 *   All other transitions are allowed, including staying on the same status.
 */
public enum TaskStatus {
    TO_DO,
    IN_PROGRESS,
    COMPLETED;

    /**
     * Parses a status from a String the way a UI/REST layer would send it,
     * e.g. "To Do", "in_progress", "Completed".
     */
    public static TaskStatus fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Status value cannot be empty");
        }
        String normalized = raw.trim().toUpperCase().replace(" ", "_");
        try {
            return TaskStatus.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown task status: " + raw);
        }
    }

    /** Human-friendly label for the frontend, e.g. IN_PROGRESS -> "In Progress". */
    public String displayName() {
        String[] parts = this.name().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            sb.append(part.charAt(0)).append(part.substring(1).toLowerCase()).append(" ");
        }
        return sb.toString().trim();
    }
}
