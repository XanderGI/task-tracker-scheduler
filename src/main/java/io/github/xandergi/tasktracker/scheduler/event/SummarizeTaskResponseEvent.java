package io.github.xandergi.tasktracker.scheduler.event;

import java.util.UUID;

public record SummarizeTaskResponseEvent(
        UUID requestId,
        SummarizeStatusCode status,
        String text
) {

    public SummarizeTaskResponseEvent {
        if (status == SummarizeStatusCode.ERROR) {
            text = null;
        }
    }
}