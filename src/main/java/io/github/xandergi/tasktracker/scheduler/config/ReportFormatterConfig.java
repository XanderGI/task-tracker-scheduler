package io.github.xandergi.tasktracker.scheduler.config;

import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ReportFormatterConfig {

    @Bean
    public ZoneId zoneId(@Value("${app.timezone}") String timezone) {
        return ZoneId.of(timezone);
    }

    @Bean
    public ReportEmailFormatter reportEmailFormatter(ZoneId zoneId, Clock clock) {
        return new ReportEmailFormatter(zoneId, clock);
    }
}