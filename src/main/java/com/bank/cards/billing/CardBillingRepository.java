package com.bank.cards.billing;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CardBillingRepository extends JpaRepository<CardBilling, Long> {
}
