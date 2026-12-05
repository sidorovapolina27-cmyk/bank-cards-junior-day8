package com.bank.cards.task;

import com.bank.cards.support.BaseKafkaTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Задание 8.4. Политики ошибок топика card-events:
 * нечитаемое сообщение — в DLT; ошибка обработки — 2 ретрая и пропуск.
 */
@Tag("task-8-4")
@DisplayName("Задание 8.4: политики ошибок топика card-events")
class Task_8_4_ErrorPoliciesTest extends BaseKafkaTest {

    @Test
    @DisplayName("Невалидный JSON не роняет приложение, не пишется в аудит и попадает в DLT")
    void garbageGoesToDlt() {
        jdbcTemplate.update("delete from card_audit");
        int before = countAudit();

        sendRaw("card-events", "oops", "not-a-json");

        await(() -> !pollRecords("card-events.DLT", 1).isEmpty(),
                "сообщение в топике card-events.DLT");

        assertThat(countAudit()).isEqualTo(before);
    }

    @Test
    @DisplayName("Ошибка обработки ретраится и после третьей неудачи сообщение пропускается")
    void processingFailureIsRetriedThenSkipped() throws InterruptedException {
        jdbcTemplate.update("delete from card_audit");

        // occurredAt=null ломает NOT NULL ограничение: обработка падает,
        // должно быть две повторные попытки (500 мс) и пропуск
        sendRaw("card-events", "2005", """
                {"cardId":2005,"oldStatus":"NEW","newStatus":"BLOCKED","changedAt":null,"reason":null}
                """);

        Thread.sleep(3000);

        assertThat(countAudit()).isZero();
    }

    @Test
    @DisplayName("ErrorHandler настроен как DefaultErrorHandler (ретраи + пропуск)")
    void errorHandlerIsConfigured() {
        CommonErrorHandler errorHandler = applicationContext.getBean(CommonErrorHandler.class);

        assertThat(errorHandler).isInstanceOf(DefaultErrorHandler.class);
    }

    private int countAudit() {
        Integer count = jdbcTemplate.queryForObject("select count(*) from card_audit", Integer.class);
        return count == null ? 0 : count;
    }
}
