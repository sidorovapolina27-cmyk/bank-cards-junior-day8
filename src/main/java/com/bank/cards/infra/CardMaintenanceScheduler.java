package com.bank.cards.infra;

import com.bank.cards.card.CardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

/**
 * Периодическое обслуживание карт.
 * ShedLock гарантирует, что при нескольких экземплярах приложения
 * задачу выполнит только один из них.
 */
@Component
public class CardMaintenanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(CardMaintenanceScheduler.class);

    private final CardService cardService;

    public CardMaintenanceScheduler(CardService cardService) {
        this.cardService = cardService;
    }

    @Scheduled(fixedDelayString = "${cards.expire-interval-ms:60000}",
            initialDelayString = "${cards.expire-initial-delay-ms:60000}")
    @SchedulerLock(name = "expireCards", lockAtMostFor = "PT5M", lockAtLeastFor = "PT10S")
    public void expireCardsPeriodically() {
        int expired = cardService.expireOverdueCards();
        if (expired > 0) {
            log.info("Переведено в статус EXPIRED карт: {}", expired);
        }
    }
}
