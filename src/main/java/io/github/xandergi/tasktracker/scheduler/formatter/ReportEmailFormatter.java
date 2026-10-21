package io.github.xandergi.tasktracker.scheduler.formatter;

import io.github.xandergi.tasktracker.scheduler.dto.TaskReportDto;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportEmailFormatter {
    private static final DateTimeFormatter TITLE_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String TITLE_TEMPLATE = "Task report for %s";

    private final DateTimeFormatter dateTimeFormatter;
    private final Clock clock;

    public ReportEmailFormatter(ZoneId zone, Clock clock) {
        this.dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(zone);
        this.clock = clock;
    }

    public String formatTitle() {
        ZoneId zone = dateTimeFormatter.getZone();
        LocalDate today = LocalDate.now(clock.withZone(zone));
        LocalDate reportDate = today.minusDays(1);

        return String.format(TITLE_TEMPLATE, TITLE_DATE_FORMATTER.format(reportDate));
    }

    public String getStubText() {
        return "stub-text for email-sender-service";
    }

    public String format(UserTasksReportDto report) {
        StringBuilder sb = new StringBuilder();

        appendSection(sb, "finished tasks:", "finished at", report.completedTasks());
        appendSection(sb, "unfinished tasks:", "created at", report.pendingTasks());

        return sb.toString();
    }

    private void appendSection(StringBuilder sb, String header, String label, List<TaskReportDto> tasks) {
        if (tasks.isEmpty()) {
            return;
        }

        sb.append(header).append("\n");

        for (TaskReportDto task : tasks) {
            sb.append(task.title())
                    .append(" (").append(label).append(" ")
                    .append(dateTimeFormatter.format(task.timestamp()))
                    .append(")\n");

            if (task.text() != null && !task.text().isBlank()) {
                sb.append("\t").append(task.text()).append("\n");
            }

            sb.append("\n");
        }

        sb.append("\n");
    }
}