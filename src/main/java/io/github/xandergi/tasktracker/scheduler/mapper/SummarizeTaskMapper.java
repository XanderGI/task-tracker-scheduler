package io.github.xandergi.tasktracker.scheduler.mapper;

import io.github.xandergi.tasktracker.scheduler.dto.TaskReportDto;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskItem;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskRequestEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Component
public class SummarizeTaskMapper {
    private final DateTimeFormatter formatter;

    public SummarizeTaskMapper(ZoneId zoneId) {
        this.formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(zoneId);
    }

    public SummarizeTaskRequestEvent toRequestEvent(UUID requestId, UserTasksReportDto report) {
        List<SummarizeTaskItem> completedTasks = report.completedTasks().stream()
                .map(this::mapToTaskItem)
                .toList();

        List<SummarizeTaskItem> pendingTasks = report.pendingTasks().stream()
                .map(this::mapToTaskItem)
                .toList();

        return new SummarizeTaskRequestEvent(requestId, completedTasks, pendingTasks);
    }

    private SummarizeTaskItem mapToTaskItem(TaskReportDto dto) {
        Instant truncateTimestamp = dto.timestamp().truncatedTo(ChronoUnit.SECONDS);

        return new SummarizeTaskItem(
                dto.title(),
                dto.text(),
                formatter.format(truncateTimestamp));
    }
}