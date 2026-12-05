package com.bank.cards.events;

import com.bank.cards.audit.CardAuditEntry;
import com.bank.cards.audit.CardAuditRepository;
import com.bank.cards.config.KafkaConsumerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
public class CardAuditConsumer {

    private static final Logger log = LoggerFactory.getLogger(CardAuditConsumer.class);

    private final CardAuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> dltKafkaTemplate;

    public CardAuditConsumer(CardAuditRepository auditRepository,
                             ObjectMapper objectMapper,
                             KafkaProperties kafkaProperties) {
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
        this.dltKafkaTemplate = KafkaConsumerConfig.createDltTemplate(kafkaProperties);
    }

    @KafkaListener(topics = "card-events", groupId = "card-display-audit")
    public void onCardStatusChanged(String payload) {
        try {
            CardStatusChangedEvent event = objectMapper.readValue(payload, CardStatusChangedEvent.class);
            auditRepository.save(CardAuditEntry.builder()
                    .cardId(event.getCardId())
                    .oldStatus(event.getOldStatus())
                    .newStatus(event.getNewStatus())
                    .reason(event.getReason())
                    .occurredAt(event.getChangedAt())
                    .build());
        } catch (Exception e) {
            log.error("Нечитаемое сообщение из card-events ушло в DLT: {}", payload, e);
            dltKafkaTemplate.send(KafkaConsumerConfig.DLT_TOPIC, payload);
        }
    }
}
