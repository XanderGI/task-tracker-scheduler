package io.github.xandergi.tasktracker.scheduler.dto;

import java.time.Instant;

public record TaskReportDto(
        String title,
        String text,
        Instant timestamp
) {
}