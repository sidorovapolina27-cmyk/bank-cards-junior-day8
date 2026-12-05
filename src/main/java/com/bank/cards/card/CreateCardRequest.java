package com.bank.cards.card;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Запрос на выпуск новой карты.
 * Статус и дата создания не передаются: новая карта всегда NEW,
 * createdAt проставляет сервер. Валюту можно не передавать —
 * она подставится по платёжной системе.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardRequest {

    @NotNull(message = "clientId обязателен")
    private Long clientId;

    @NotBlank(message = "pan обязателен")
    @Pattern(regexp = "\\d{16}", message = "pan должен состоять ровно из 16 цифр")
    private String pan;

    @NotBlank(message = "cardHolderName обязателен")
    private String cardHolderName;

    @NotNull(message = "cardType обязателен")
    private CardType cardType;

    @NotNull(message = "paymentSystem обязательна")
    private PaymentSystem paymentSystem;

    @PastOrPresent(message = "validFrom не может быть в будущем")
    private LocalDate validFrom;

    @Future(message = "validTo должен быть в будущем")
    private LocalDate validTo;

    @NotBlank(message = "productName обязателен")
    private String productName;

    private String currencyCode;
}
