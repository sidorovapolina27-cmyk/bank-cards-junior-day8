package com.bank.cards.task;

import com.bank.cards.card.CardService;
import com.bank.cards.support.BaseKafkaTest;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Задание 8.1. Публикация события о смене статуса карты.
 */
@Tag("task-8-1")
@DisplayName("Задание 8.1: событие CardStatusChangedEvent в топике card-events")
class Task_8_1_StatusEventTest extends BaseKafkaTest {

    @Autowired
    private CardService cardService;

    @Test
    @Transactional
    @DisplayName("Блокировка карты публикует событие ACTIVE -> BLOCKED с ключом-идентификатором")
    void blockPublishesEvent() throws Exception {
        cardService.blockCard(2001L);

        await(() -> !pollRecords("card-events", 10).isEmpty(),
                "событие в топике card-events после блокировки");

        List<ConsumerRecord<String, byte[]>> records = pollRecords("card-events", 10);
        ConsumerRecord<String, byte[]> record = records.stream()
                .filter(r -> "2001".equals(r.key()))
                .findFirst()
                .orElseThrow();

        String json = new String(record.value());
        assertThat((int) JsonPath.<Integer>read(json, "$.cardId")).isEqualTo(2001);
        assertThat(JsonPath.<String>read(json, "$.oldStatus")).isEqualTo("ACTIVE");
        assertThat(JsonPath.<String>read(json, "$.newStatus")).isEqualTo("BLOCKED");
        assertThat(JsonPath.<String>read(json, "$.changedAt")).isNotEmpty();
    }

    @Test
    @Transactional
    @DisplayName("Закрытие карты публикует событие со статусом CLOSED")
    void closePublishesEvent() {
        cardService.closeCard(2008L);

        await(() -> pollRecords("card-events", 10).stream()
                        .anyMatch(r -> new String(r.value()).contains("\"newStatus\":\"CLOSED\"")),
                "событие с newStatus=CLOSED");

        String json = pollRecords("card-events", 10).stream()
                .map(r -> new String(r.value()))
                .filter(s -> s.contains("\"newStatus\":\"CLOSED\""))
                .findFirst()
                .orElseThrow();
        assertThat((int) JsonPath.<Integer>read(json, "$.cardId")).isEqualTo(2008);
        assertThat(JsonPath.<String>read(json, "$.oldStatus")).isEqualTo("ACTIVE");
    }
}
