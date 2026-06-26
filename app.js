package com.devtask.service;

import com.devtask.repository.TaskRepository;
import com.devtask.util.AppLogger;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service layer for generating reports. Delegates the actual aggregation
 * SQL to TaskRepository and focuses on shaping the response for the
 * presentation layer (rounding numbers, friendly keys, etc).
 */
public class ReportService {

    private final TaskRepository taskRepository;

    public ReportService() {
        this.taskRepository = new TaskRepository();
    }

    public ReportService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Map<String, Integer> getTasksPerUser() {
        AppLogger.info(ReportService.class, "Generating tasks-per-user report");
        return taskRepository.countTasksPerUser();
    }

    public Map<String, Integer> getStatusSummary() {
        AppLogger.info(ReportService.class, "Generating status summary report");
        return taskRepository.countByStatus();
    }

    public Map<String, Object> getCompletionStatistics() {
        AppLogger.info(ReportService.class, "Generating completion statistics report");
        double rate = taskRepository.calculateCompletionRate();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("completionRatePercent", Math.round(rate * 100.0) / 100.0);
        result.put("statusBreakdown", taskRepository.countByStatus());
        return result;
    }

    /** Convenience method that bundles all three reports into one response. */
    public Map<String, Object> getFullReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("tasksPerUser", getTasksPerUser());
        report.put("statusSummary", getStatusSummary());
        report.put("completionStatistics", getCompletionStatistics());
        return report;
    }
}
