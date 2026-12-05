package com.bank.cards.billing;

import com.bank.cards.card.CardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
public class BillingEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(BillingEventsConsumer.class);

    private final CardBillingRepository billingRepository;
    private final CardRepository cardRepository;
    private final ObjectMapper objectMapper;

    public BillingEventsConsumer(CardBillingRepository billingRepository,
                                 CardRepository cardRepository,
                                 ObjectMapper objectMapper) {
        this.billingRepository = billingRepository;
        this.cardRepository = cardRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "card-billing-events", groupId = "card-display-billing")
    public void onBillingEvent(String payload) {
        BillingEvent event;
        try {
            event = objectMapper.readValue(payload, BillingEvent.class);
        } catch (Exception e) {
            log.warn("Нечитаемое начисление пропущено: {}", payload);
            return;
        }

        String reason = validate(event);
        String status = (reason == null) ? CardBilling.STATUS_PROCESSED : CardBilling.STATUS_FAILED;
        if (reason != null) {
            log.warn("Начисление {} сохранено как FAILED: {}", event.getBillingId(), reason);
        }

        billingRepository.save(CardBilling.builder()
                .cardId(event.getCardId())
                .billingId(event.getBillingId())
                .amount(event.getAmount())
                .status(status)
                .reason(reason)
                .occurredAt(event.getOccurredAt())
                .build());
    }

    private String validate(BillingEvent event) {
        if (event.getAmount() == null || event.getAmount().signum() <= 0) {
            return "Сумма начисления должна быть положительной";
        }
        if (event.getCardId() == null || !cardRepository.existsById(event.getCardId())) {
            return "Карта не найдена";
        }
        return null;
    }
}
