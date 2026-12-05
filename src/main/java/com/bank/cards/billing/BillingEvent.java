package com.bank.cards.billing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BillingEvent {

    private Long cardId;
    private String billingId;
    private BigDecimal amount;
    private LocalDateTime occurredAt;
}
