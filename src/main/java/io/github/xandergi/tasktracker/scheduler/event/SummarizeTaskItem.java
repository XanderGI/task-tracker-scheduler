package io.github.xandergi.tasktracker.scheduler.event;

public record SummarizeTaskItem(
        String title,
        String text,
        String timestamp
) {
}