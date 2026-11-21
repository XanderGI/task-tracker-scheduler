package io.github.xandergi.tasktracker.scheduler.dto;

import java.time.Instant;
import java.util.UUID;

public record LatestReportWriteDto(
        String email,
        UUID requestId,
        Instant requestedAt,
        Instant generatedAt,
        String text
) {
}