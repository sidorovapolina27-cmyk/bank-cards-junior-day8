package com.bank.cards.events;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация событий о смене статусов карт в топик card-events.
 * Ключ сообщения — идентификатор карты.
 */
@Component
public class CardEventPublisher {

    public static final String TOPIC = "card-events";

    private final KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate;

    public CardEventPublisher(KafkaTemplate<String, CardStatusChangedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CardStatusChangedEvent event) {
        throw new UnsupportedOperationException("Не реализовано: задание 8.1");
    }
}
