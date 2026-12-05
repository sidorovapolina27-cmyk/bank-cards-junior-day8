package com.bank.cards.infra;

import com.bank.cards.card.PaymentSystem;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Генератор номеров карт (PAN).
 * Учебный генератор: префикс платёжной системы + случайные цифры,
 * без проверки по алгоритму Луна.
 */
@Component
public class CardNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Генерирует новый 16-значный PAN с корректным префиксом платёжной системы. */
    public String generateNewPan(PaymentSystem paymentSystem) {
        String prefix = switch (paymentSystem) {
            case MIR -> "2204";
            case VISA -> "4555";
            case MASTERCARD -> "5255";
        };
        StringBuilder pan = new StringBuilder(prefix);
        while (pan.length() < 16) {
            pan.append(RANDOM.nextInt(10));
        }
        return pan.toString();
    }
}
