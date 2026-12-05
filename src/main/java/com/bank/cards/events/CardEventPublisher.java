package com.bank.cards.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация событий о смене статусов карт в топик card-events.
 * Ключ сообщения — идентификатор карты.
 * Отправка fire-and-forget: недоступность Kafka не ломает основную операцию.
 */
@Component
public class CardEventPublisher {

    public static final String TOPIC = "card-events";

    private static final Logger log = LoggerFactory.getLogger(CardEventPublisher.class);

    private final KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate;

    public CardEventPublisher(KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CardStatusChangedEvent event) {
        try {
            kafkaTemplate.send(TOPIC, String.valueOf(event.getCardId()), event);
        } catch (Exception e) {
            log.error("Не удалось опубликовать событие {}: {}", event, e.getMessage());
        }
    }
}
