package com.devtask.concurrency;

import com.devtask.model.ActivityLog;
import com.devtask.model.Notification;
import com.devtask.repository.ActivityLogRepository;
import com.devtask.repository.NotificationRepository;
import com.devtask.util.AppLogger;

/**
 * Background job that runs on a worker thread from TaskExecutorManager's
 * fixed thread pool whenever a task is created, assigned, or has its
 * status changed.
 *
 * This is the concrete demonstration of the required workflow:
 *   Main thread:        save task (TaskService / TaskRepository)
 *   Background thread:  generate notification + activity log (this class)
 *
 * Implements Runnable directly (not Callable) since we don't need a
 * return value back on the main thread - this keeps it at the
 * "beginner-level concurrency" the project calls for.
 */
public class NotificationTask implements Runnable {

    private final Long taskId;
    private final Long projectId;
    private final Long assignedUserId;
    private final Long actingUserId;
    private final String actionType;
    private final String logMessage;
    private final String notificationMessage;

    private final NotificationRepository notificationRepository;
    private final ActivityLogRepository activityLogRepository;

    public NotificationTask(Long taskId, Long projectId, Long assignedUserId, Long actingUserId,
                             String actionType, String logMessage, String notificationMessage) {
        this.taskId = taskId;
        this.projectId = projectId;
        this.assignedUserId = assignedUserId;
        this.actingUserId = actingUserId;
        this.actionType = actionType;
        this.logMessage = logMessage;
        this.notificationMessage = notificationMessage;
        this.notificationRepository = new NotificationRepository();
        this.activityLogRepository = new ActivityLogRepository();
    }

    @Override
    public void run() {
        // IMPORTANT: this entire method runs on a background worker thread,
        // NOT the thread that handled the original HTTP request. The
        // try-catch here is essential - an uncaught exception inside a
        // Runnable submitted to an ExecutorService is silently swallowed
        // by the pool and would otherwise never be logged anywhere.
        try {
            AppLogger.info(NotificationTask.class,
                    "Background job started for taskId=" + taskId + " action=" + actionType);

            // 1. Write the activity log entry.
            ActivityLog log = new ActivityLog(taskId, projectId, actingUserId, actionType, logMessage);
            activityLogRepository.save(log);

            // 2. Generate a notification for the affected user (if any).
            if (assignedUserId != null && notificationMessage != null) {
                Notification notification = new Notification(assignedUserId, taskId, notificationMessage);
                notificationRepository.save(notification);
            }

            AppLogger.info(NotificationTask.class,
                    "Background job completed for taskId=" + taskId + " action=" + actionType);

        } catch (Exception e) {
            // Catch-all so a failure here (e.g. DB hiccup) never crashes the
            // worker thread or goes unnoticed. The main task-save operation
            // already succeeded on the main thread, so this is "best effort"
            // notification/logging - exactly as described in the requirements.
            AppLogger.error(NotificationTask.class,
                    "Background job FAILED for taskId=" + taskId + " action=" + actionType, e);
        }
    }
}
