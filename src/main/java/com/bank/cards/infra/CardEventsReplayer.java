package com.bank.cards.infra;

import com.bank.cards.card.CardStatus;
import com.bank.cards.events.CardStatusChangedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Dev-утилита: переигрывает пример события смены статуса в топик card-events.
 * Используется для ручной проверки консюмера и журнала аудита.
 */
@Component
public class CardEventsReplayer {

    private final KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate;

    public CardEventsReplayer(KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void replaySample(long cardId) {
        CardStatusChangedEvent event = new CardStatusChangedEvent(
                cardId,
                CardStatus.BLOCKED,
                CardStatus.ACTIVE,
                LocalDateTime.now(),
                "Только вручную"
        );
        kafkaTemplate.send("card-events", String.valueOf(cardId), event);
    }
}
