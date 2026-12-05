package com.bank.cards.task;

import com.bank.cards.support.BaseKafkaTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Задание 8.2. Консюмер пишет события в журнал card_audit.
 */
@Tag("task-8-2")
@DisplayName("Задание 8.2: консюмер card-events пишет в card_audit")
class Task_8_2_AuditConsumerTest extends BaseKafkaTest {

    private static final String SELECT_COUNT = "select count(*) from card_audit";

    @Test
    @DisplayName("Событие смены статуса попадает в card_audit со всеми полями")
    void eventIsAudited() {
        jdbcTemplate.update("delete from card_audit");

        sendRaw("card-events", "2005",
                "{\"cardId\":2005,\"oldStatus\":\"NEW\",\"newStatus\":\"BLOCKED\",\"changedAt\":\"2026-02-14T20:10:00\"}");

        await(() -> jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class) == 1,
                "запись в card_audit");

        var row = jdbcTemplate.queryForMap(
                "select card_id, old_status, new_status, occurred_at from card_audit");
        assertThat(((Number) row.get("card_id")).longValue()).isEqualTo(2005L);
        assertThat((String) row.get("old_status")).isEqualTo("NEW");
        assertThat((String) row.get("new_status")).isEqualTo("BLOCKED");
        assertThat(row.get("occurred_at")).isNotNull();
    }

    @Test
    @DisplayName("Несколько событий — несколько записей в журнале")
    void severalEventsAreAudited() {
        jdbcTemplate.update("delete from card_audit");

        sendRaw("card-events", "2001",
                "{\"cardId\":2001,\"oldStatus\":\"ACTIVE\",\"newStatus\":\"BLOCKED\",\"changedAt\":\"2026-02-14T20:10:00\"}");
        sendRaw("card-events", "2003",
                "{\"cardId\":2003,\"oldStatus\":\"CLOSED\",\"newStatus\":\"CLOSED\",\"changedAt\":\"2026-02-14T20:10:00\"}");

        await(() -> jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class) == 2,
                "две записи в card_audit");
    }
}
