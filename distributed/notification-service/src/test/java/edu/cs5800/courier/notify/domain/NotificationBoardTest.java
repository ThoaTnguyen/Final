package edu.cs5800.courier.notify.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationBoardTest {

    @Test
    void postingNotifiesEveryObserver() {
        MetricsObserver metrics = new MetricsObserver();
        TranscriptObserver transcript = new TranscriptObserver();
        NotificationBoard board = new NotificationBoard(List.of(metrics, transcript));

        board.post(new Notification("ORDER_PLACED", "ord-1", "Grace ordered", Instant.parse("2026-12-04T18:00:00Z")));

        assertThat(board.all()).hasSize(1);
        assertThat(metrics.snapshot()).containsEntry("ORDER_PLACED", 1L);
        assertThat(transcript.lines().getFirst()).contains("Grace ordered");
    }

    @Test
    void postingTheSameNoticeTwiceKeepsOne() {
        MetricsObserver metrics = new MetricsObserver();
        NotificationBoard board = new NotificationBoard(List.of(metrics));
        Notification notice = new Notification(
                "ORDER_PLACED", "ord-1", "Grace ordered", Instant.parse("2026-12-04T18:00:00Z"));

        board.post(notice);
        board.post(new Notification(
                "ORDER_PLACED", "ord-1", "Grace ordered again", Instant.parse("2026-12-04T18:01:00Z")));

        assertThat(board.all()).containsExactly(notice);
        assertThat(metrics.snapshot()).containsEntry("ORDER_PLACED", 1L);
    }
}
