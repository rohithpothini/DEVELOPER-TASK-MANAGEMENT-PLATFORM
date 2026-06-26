package com.devtask.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tiny, dependency-free logging helper.
 *
 * In a real production system this would be replaced by SLF4J + Logback,
 * but for this project we keep it simple and beginner-friendly while still
 * producing readable, leveled, timestamped log lines - which is exactly
 * what the "debugging" requirement of this project asks for.
 *
 * Usage:
 *   AppLogger.info(TaskService.class, "Task created with id=5");
 *   AppLogger.error(TaskService.class, "Failed to save task", exception);
 */
public final class AppLogger {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AppLogger() {
        // utility class - prevent instantiation
    }

    public static void info(Class<?> source, String message) {
        log("INFO", source, message, null);
    }

    public static void warn(Class<?> source, String message) {
        log("WARN", source, message, null);
    }

    public static void error(Class<?> source, String message, Throwable throwable) {
        log("ERROR", source, message, throwable);
    }

    public static void debug(Class<?> source, String message) {
        log("DEBUG", source, message, null);
    }

    private static void log(String level, Class<?> source, String message, Throwable throwable) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String threadName = Thread.currentThread().getName();
        String line = String.format("[%s] [%s] [%s] [%s] %s",
                timestamp, level, threadName, source.getSimpleName(), message);

        if ("ERROR".equals(level)) {
            System.err.println(line);
            if (throwable != null) {
                System.err.println("    Caused by: " + throwable.getClass().getSimpleName()
                        + " - " + throwable.getMessage());
            }
        } else {
            System.out.println(line);
        }
    }
}
