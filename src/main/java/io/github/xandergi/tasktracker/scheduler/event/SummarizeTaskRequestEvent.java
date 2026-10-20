package io.github.xandergi.tasktracker.scheduler.event;

import java.util.List;
import java.util.UUID;

public record SummarizeTaskRequestEvent(
        UUID requestId,
        List<SummarizeTaskItem> completedTasks,
        List<SummarizeTaskItem> pendingTasks
) {
}