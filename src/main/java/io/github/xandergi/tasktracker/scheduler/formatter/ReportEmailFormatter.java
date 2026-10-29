package io.github.xandergi.tasktracker.scheduler.formatter;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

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
        return """
                 К сожалению, автоматический отчет по задачам не смог сформироваться\s
                        из-за временных технических неполадок на стороне сервиса.
                """;
    }
}