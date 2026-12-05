package edu.cs5800.courier.notify.config;

import edu.cs5800.courier.notify.domain.MetricsObserver;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import edu.cs5800.courier.notify.domain.TranscriptObserver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class NotificationConfig {

    @Bean
    MetricsObserver metricsObserver() {
        return new MetricsObserver();
    }

    @Bean
    TranscriptObserver transcriptObserver() {
        return new TranscriptObserver();
    }

    @Bean
    NotificationBoard notificationBoard(MetricsObserver metrics, TranscriptObserver transcript) {
        return new NotificationBoard(List.of(metrics, transcript));
    }
}
