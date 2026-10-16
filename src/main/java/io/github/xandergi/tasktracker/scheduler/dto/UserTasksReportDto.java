package io.github.xandergi.tasktracker.scheduler.dto;

import java.util.List;

public record UserTasksReportDto(
        String email,
        List<TaskReportDto> completedTasks,
        List<TaskReportDto> pendingTasks
) {
}