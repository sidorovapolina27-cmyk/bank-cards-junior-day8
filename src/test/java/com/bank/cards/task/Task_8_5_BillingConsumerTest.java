package com.bank.cards.task;

import com.bank.cards.support.BaseKafkaTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Задание 8.5. Консюмер начислений: политика обязательной обработки.
 */
@Tag("task-8-5")
@DisplayName("Задание 8.5: card-billing-events — PROCESSED/FAILED без ретраев")
class Task_8_5_BillingConsumerTest extends BaseKafkaTest {

    private static final String SELECT_COUNT = "select count(*) from card_billings";

    @Test
    @DisplayName("Корректное начисление сохраняется со статусом PROCESSED")
    void validBillingIsProcessed() {
        jdbcTemplate.update("delete from card_billings");

        sendRaw("card-billing-events", "BILL-1",
                "{\"cardId\":2001,\"billingId\":\"BILL-1\",\"amount\":150.50,\"occurredAt\":\"2026-02-14T20:10:00\"}");

        await(() -> jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class) == 1,
                "запись в card_billings");

        var row = jdbcTemplate.queryForMap("select card_id, amount, status, reason from card_billings");
        assertThat(((Number) row.get("card_id")).longValue()).isEqualTo(2001L);
        assertThat(row.get("status")).isEqualTo("PROCESSED");
        assertThat(row.get("reason")).isNull();
    }

    @Test
    @DisplayName("Начисление по неизвестной карте — FAILED с причиной «Карта не найдена»")
    void unknownCardIsFailed() {
        jdbcTemplate.update("delete from card_billings");

        sendRaw("card-billing-events", "BILL-2",
                "{\"cardId\":888888,\"billingId\":\"BILL-2\",\"amount\":100.00,\"occurredAt\":\"2026-02-14T20:10:00\"}");

        await(() -> jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class) == 1,
                "запись в card_billings");

        var row = jdbcTemplate.queryForMap("select status, reason from card_billings");
        assertThat(row.get("status")).isEqualTo("FAILED");
        assertThat((String) row.get("reason")).contains("не найдена");
    }

    @Test
    @DisplayName("Начисление с неположительной суммой — FAILED с причиной про сумму")
    void nonPositiveAmountIsFailed() {
        jdbcTemplate.update("delete from card_billings");

        sendRaw("card-billing-events", "BILL-3",
                "{\"cardId\":2001,\"billingId\":\"BILL-3\",\"amount\":0,\"occurredAt\":\"2026-02-14T20:10:00\"}");

        await(() -> jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class) == 1,
                "запись в card_billings");

        var row = jdbcTemplate.queryForMap("select status, reason from card_billings");
        assertThat(row.get("status")).isEqualTo("FAILED");
        assertThat((String) row.get("reason")).contains("положительной");
    }

    @Test
    @DisplayName("Нечитаемое начисление пропускается: записей нет, приложение живо")
    void garbageIsSkipped() throws InterruptedException {
        jdbcTemplate.update("delete from card_billings");

        sendRaw("card-billing-events", "oops", "not-a-json");

        Thread.sleep(2000);

        assertThat(countBillings()).isZero();
    }

    private int countBillings() {
        Integer count = jdbcTemplate.queryForObject(SELECT_COUNT, Integer.class);
        return count == null ? 0 : count;
    }
}
