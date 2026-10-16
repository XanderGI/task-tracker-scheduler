package io.github.xandergi.tasktracker.scheduler.event;

public record ReportTaskEvent(
        String recipient,
        String title,
        String text
) {
}