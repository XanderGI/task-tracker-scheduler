package io.github.xandergi.tasktracker.scheduler.publisher;

import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;

public interface TaskReportNotificationPublisher {

    void sendTaskReport(UserTasksReportDto userTasksReport);
}