package com.bank.cards.limit;

/**
 * Лимит такого типа для карты уже задан.
 */
public class LimitAlreadyExistsException extends RuntimeException {

    public LimitAlreadyExistsException(long cardId, LimitType limitType) {
        super("Лимит " + limitType + " для карты " + cardId + " уже задан");
    }
}
