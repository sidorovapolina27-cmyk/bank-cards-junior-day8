package com.bank.cards.events;

import com.bank.cards.card.CardStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Событие об изменении статуса карты (публикуется в Kafka, топик card-events).
 */
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CardStatusChangedEvent {

    private Long cardId;
    private CardStatus oldStatus;
    private CardStatus newStatus;
    private LocalDateTime changedAt;
    private String reason;
}
