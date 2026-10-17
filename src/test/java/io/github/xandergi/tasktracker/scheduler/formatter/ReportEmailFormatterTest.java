package io.github.xandergi.tasktracker.scheduler.formatter;

import io.github.xandergi.tasktracker.scheduler.dto.TaskReportDto;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ReportEmailFormatterTest {
    @Test
    void onlyPending_hasNoCompletedSection() {
        ReportEmailFormatter formatter = new ReportEmailFormatter(ZoneId.of("UTC"), Clock.systemUTC());
        UserTasksReportDto report = new UserTasksReportDto("a@b.c", List.of(),
                List.of(new TaskReportDto("Купить молоко", "2 литра",
                        Instant.parse("2026-10-14T10:00:00Z"))));

        String result = formatter.format(report);

        assertThat(result)
                .doesNotContain("Завершённые")
                .contains("Купить молоко")
                .contains("14.10.2026 10:00");
    }

    @Test
    void format_whenTextIsNull_doesNotPrintNull() {
        ReportEmailFormatter formatter = new ReportEmailFormatter(ZoneId.of("UTC"), Clock.systemUTC());
        UserTasksReportDto report = new UserTasksReportDto("a@b.c", List.of(),
                List.of(new TaskReportDto("Купить молоко", null,
                        Instant.parse("2026-10-16T10:00:00Z"))));

        String result = formatter.format(report);

        assertThat(result)
                .contains("Купить молоко")
                .doesNotContain("null");
    }
}