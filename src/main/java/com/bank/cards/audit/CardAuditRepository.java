package com.bank.cards.audit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CardAuditRepository extends JpaRepository<CardAuditEntry, Long> {
}
