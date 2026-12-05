package com.bank.cards.common;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Единый формат ошибок API.
 */
@Getter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
public class ErrorResponse {

    private final String code;
    private final String message;
    private final LocalDateTime timestamp;
    /** Детали ошибки (например, список нарушений валидации). Может быть null. */
    private final List<String> details;
}
