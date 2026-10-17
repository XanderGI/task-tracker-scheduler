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
    public ReportEmailFormatter reportEmailFormatter(
            @Value("${app.timezone}") String timezone,
            Clock clock
    ) {
        return new ReportEmailFormatter(ZoneId.of(timezone), clock);
    }
}