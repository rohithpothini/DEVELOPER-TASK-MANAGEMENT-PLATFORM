package com.devtask.concurrency;

import com.devtask.util.AppLogger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Central manager for the application's background thread pool.
 *
 * WHY a fixed thread pool:
 *   Background work here (writing a notification + an activity log row)
 *   is lightweight and short-lived. A fixed pool gives predictable resource
 *   usage - we never spawn unbounded threads no matter how many tasks get
 *   assigned at once. This is intentionally "beginner-level" concurrency:
 *   ExecutorService + Runnable, no custom thread pools, no CompletableFuture
 *   chains, no reactive frameworks.
 *
 * Lifecycle:
 *   - One ExecutorService is created when the application starts.
 *   - submit(...) is called from TaskService whenever a task is assigned.
 *   - shutdown() MUST be called when the application stops, so the JVM
 *     doesn't hang waiting on daemon-less worker threads.
 *
 * This class is a singleton-style holder so every part of the app shares
 * the same bounded pool instead of each service creating its own (which
 * would defeat the purpose of bounding resource usage).
 */
public final class TaskExecutorManager {

    private static final int THREAD_POOL_SIZE = 4;
    private static final TaskExecutorManager INSTANCE = new TaskExecutorManager();

    private final ExecutorService executorService;

    private TaskExecutorManager() {
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE, runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("devtask-worker-" + thread.threadId());
            // Daemon threads so a forgotten shutdown() doesn't prevent JVM exit
            // during development; in production we still call shutdown() explicitly.
            thread.setDaemon(true);
            return thread;
        });
        AppLogger.info(TaskExecutorManager.class,
                "Background thread pool started with " + THREAD_POOL_SIZE + " threads");
    }

    public static TaskExecutorManager getInstance() {
        return INSTANCE;
    }

    /**
     * Submits a background job (e.g. NotificationTask) to the fixed thread pool.
     * Exceptions thrown inside the Runnable are caught by the Runnable itself
     * (see NotificationTask) so one failing job never crashes a worker thread
     * or silently disappears.
     */
    public void submit(Runnable task) {
        try {
            executorService.submit(task);
        } catch (Exception e) {
            // Defensive catch in case the pool itself is saturated/rejecting.
            AppLogger.error(TaskExecutorManager.class, "Failed to submit background task", e);
        }
    }

    /**
     * Gracefully shuts down the thread pool:
     *   1. Stop accepting new tasks.
     *   2. Wait up to 5 seconds for in-flight tasks to finish.
     *   3. Force-shutdown if they don't finish in time.
     * This should be called once, when the application is stopping
     * (see Main.java's shutdown hook).
     */
    public void shutdown() {
        AppLogger.info(TaskExecutorManager.class, "Shutting down background thread pool...");
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                AppLogger.warn(TaskExecutorManager.class,
                        "Background tasks did not finish in time - forcing shutdown");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            AppLogger.error(TaskExecutorManager.class,
                    "Interrupted while waiting for background tasks to finish", e);
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        AppLogger.info(TaskExecutorManager.class, "Background thread pool stopped");
    }
}
