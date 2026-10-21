package io.github.xandergi.tasktracker.scheduler.publisher;

import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;

public interface TaskReportNotificationPublisher {

    void sendReport(ReportTaskEvent event);
}