package com.bank.cards.task;

import com.bank.cards.support.BaseKafkaTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Задание 8.3. Поле reason в событии и в журнале аудита.
 */
@Tag("task-8-3")
@DisplayName("Задание 8.3: reason доезжает от события до card_audit")
class Task_8_3_EventReasonTest extends BaseKafkaTest {

    @Test
    @DisplayName("Событие с reason сохраняет причину в card_audit")
    void reasonIsAudited() {
        jdbcTemplate.update("delete from card_audit");

        sendRaw("card-events", "2002",
                "{\"cardId\":2002,\"oldStatus\":\"BLOCKED\",\"newStatus\":\"ACTIVE\",\"changedAt\":\"2026-02-14T20:10:00\",\"reason\":\"Клиент запросил разблокировку\"}");

        await(() -> jdbcTemplate.queryForObject(
                        "select count(*) from card_audit where card_id = 2002", Integer.class) == 1,
                "запись по карте 2002 в card_audit");

        String reason = jdbcTemplate.queryForObject(
                "select reason from card_audit where card_id = 2002", String.class);
        assertThat(reason).isEqualTo("Клиент запросил разблокировку");
    }

    @Test
    @DisplayName("Событие без reason оставляет reason пустым, но запись создаётся")
    void nullReasonIsOk() {
        jdbcTemplate.update("delete from card_audit");

        sendRaw("card-events", "2006",
                "{\"cardId\":2006,\"oldStatus\":\"ACTIVE\",\"newStatus\":\"BLOCKED\",\"changedAt\":\"2026-02-14T20:10:00\",\"reason\":null}");

        await(() -> jdbcTemplate.queryForObject(
                        "select count(*) from card_audit where card_id = 2006", Integer.class) == 1,
                "запись по карте 2006 в card_audit");

        String reason = jdbcTemplate.queryForObject(
                "select reason from card_audit where card_id = 2006", String.class);
        assertThat(reason).isNull();
    }
}
