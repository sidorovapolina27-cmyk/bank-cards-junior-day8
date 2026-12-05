package com.bank.cards.card;

import com.bank.cards.client.ClientNotFoundException;
import com.bank.cards.client.ClientRepository;
import com.bank.cards.events.CardEventPublisher;
import com.bank.cards.events.CardStatusChangedEvent;
import com.bank.cards.infra.CardNumberGenerator;
import com.bank.cards.limit.CardLimit;
import com.bank.cards.limit.CardLimitRepository;
import com.bank.cards.limit.CreateLimitRequest;
import com.bank.cards.limit.LimitAlreadyExistsException;
import com.bank.cards.limit.LimitDto;
import com.bank.cards.limit.LimitMapper;
import com.bank.cards.limit.LimitType;
import com.bank.cards.transaction.Transaction;
import com.bank.cards.transaction.TransactionDto;
import com.bank.cards.transaction.TransactionMapper;
import com.bank.cards.transaction.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CardService {

    private static final String DEFAULT_CURRENCY = "RUB";

    private final CardRepository cardRepository;
    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;
    private final CardLimitRepository cardLimitRepository;
    private final CardMapper cardMapper;
    private final TransactionMapper transactionMapper;
    private final LimitMapper limitMapper;
    private final CardNumberGenerator cardNumberGenerator;
    private final CardEventPublisher cardEventPublisher;


    public CardService(CardRepository cardRepository,
                       ClientRepository clientRepository,
                       TransactionRepository transactionRepository,
                       CardLimitRepository cardLimitRepository,
                       CardMapper cardMapper,
                       TransactionMapper transactionMapper,
                       LimitMapper limitMapper,
                       CardNumberGenerator cardNumberGenerator, CardEventPublisher cardEventPublisher) {
        this.cardRepository = cardRepository;
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
        this.cardLimitRepository = cardLimitRepository;
        this.cardMapper = cardMapper;
        this.transactionMapper = transactionMapper;
        this.limitMapper = limitMapper;
        this.cardNumberGenerator = cardNumberGenerator;
        this.cardEventPublisher = cardEventPublisher;
    }

    public CardDto getCard(long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        return cardMapper.toDto(card);
    }

    public CardDetailsDto getCardDetails(long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        var client = clientRepository.findById(card.getClientId())
                .orElseThrow(() -> new CardNotFoundException(id));
        return cardMapper.toDetailsDto(card, client);
    }

    public CardListItemDto getCardSummary(long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        return cardMapper.toListItemDto(card);
    }

    public CardExportDto getCardExport(long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        return cardMapper.toExportDto(card);
    }

    public ClientCardsReportDto getCardsReport(long clientId) {
        var client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        List<CardListItemDto> cards = cardMapper.toListItemDtoList(
                cardRepository.findByClientIdOrderByIdAsc(clientId));
        int totalActive = (int) cards.stream()
                .filter(card -> card.getStatus() == CardStatus.ACTIVE)
                .count();
        return new ClientCardsReportDto(clientId, client.getFullName(), cards, totalActive);
    }

    public List<CardDto> getCardsByClient(long clientId) {
        return getCardsByClient(clientId, null);
    }

    public List<CardDto> getCardsByClient(long clientId, CardStatus status) {
        List<Card> cards = (status == null)
                ? cardRepository.findByClientIdOrderByIdAsc(clientId)
                : cardRepository.findByClientIdAndStatusOrderByIdAsc(clientId, status);
        return cardMapper.toDtoList(cards);
    }

    public List<CardShortDto> getCardShortsByClient(long clientId, CardStatus status) {
        List<Card> cards = (status == null)
                ? cardRepository.findByClientIdOrderByIdAsc(clientId)
                : cardRepository.findByClientIdAndStatusOrderByIdAsc(clientId, status);
        return cardMapper.toShortDtoList(cards);
    }

    public List<CardDto> getExpiringCards(long clientId, int days) {
        LocalDate today = LocalDate.now();
        return cardMapper.toDtoList(
                cardRepository.findExpiringCards(clientId, today, today.plusDays(days)));
    }

    public List<CardDto> getAllCards() {
        return cardMapper.toDtoList(cardRepository.findAllByOrderByCreatedAtDescIdDesc());
    }

    public List<TransactionDto> getCardTransactions(long cardId) {
        requireCard(cardId);
        return transactionMapper.toDtoList(
                transactionRepository.findByCardIdOrderByOccurredAtDescIdDesc(cardId));
    }

    public Page<TransactionDto> getCardTransactionsPage(long cardId, Pageable pageable) {
        requireCard(cardId);
        Page<Transaction> page = transactionRepository.findByCardId(cardId, pageable);
        return new PageImpl<>(transactionMapper.toDtoList(page.getContent()), pageable, page.getTotalElements());
    }

    public List<TransactionDto> getCardTransactionsBetween(long cardId, LocalDateTime from, LocalDateTime to) {
        requireCard(cardId);
        return transactionMapper.toDtoList(
                transactionRepository.findByCardIdAndOccurredAtBetweenOrderByOccurredAtDescIdDesc(cardId, from, to));
    }

    public List<LimitDto> getCardLimits(long cardId) {
        requireCard(cardId);
        return limitMapper.toDtoList(cardLimitRepository.findByCardIdOrderByIdAsc(cardId));
    }

    public LimitDto addLimit(long cardId, CreateLimitRequest request) {
        requireCard(cardId);
        if (cardLimitRepository.existsByCardIdAndLimitType(cardId, request.getLimitType())) {
            throw new LimitAlreadyExistsException(cardId, request.getLimitType());
        }
        CardLimit limit = cardLimitRepository.save(CardLimit.builder()
                .cardId(cardId)
                .limitType(request.getLimitType())
                .amount(request.getAmount())
                .build());
        return limitMapper.toDto(limit);
    }

    /** Блокировка: разрешена только для активной карты. */
    public CardDto blockCard(long id) {
        Card card = requireCard(id);
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new CardOperationException(
                    "Блокировка возможна только для карты в статусе ACTIVE, текущий статус: " + card.getStatus());
        }
        card.setStatus(CardStatus.BLOCKED);
        Card saved = cardRepository.save(card);
        publishStatusChange(saved, CardStatus.ACTIVE);
        return cardMapper.toDto(saved);
    }

    /** Разблокировка: разрешена только для заблокированной карты. */
    public CardDto unblockCard(long id) {
        Card card = requireCard(id);
        if (card.getStatus() != CardStatus.BLOCKED) {
            throw new CardOperationException(
                    "Разблокировка возможна только для карты в статусе BLOCKED, текущий статус: " + card.getStatus());
        }
        card.setStatus(CardStatus.ACTIVE);
        Card saved = cardRepository.save(card);
        publishStatusChange(saved, CardStatus.BLOCKED);
        return cardMapper.toDto(saved);
    }

    /**
     * Перевыпуск: старая карта закрывается, выпускается новая с новым PAN,
     * теми же продуктом и клиентом; срок — 4 года с сегодня.
     */
    public CardDto reissueCard(long id) {
        Card oldCard = requireCard(id);
        if (oldCard.getStatus() == CardStatus.CLOSED) {
            throw new CardOperationException("Закрытая карта " + id + " не подлежит перевыпуску");
        }

        Card newCard = new Card();
        newCard.setClientId(oldCard.getClientId());
        newCard.setPan(cardNumberGenerator.generateNewPan(oldCard.getPaymentSystem()));
        newCard.setCardHolderName(oldCard.getCardHolderName());
        newCard.setCardType(oldCard.getCardType());
        newCard.setPaymentSystem(oldCard.getPaymentSystem());
        newCard.setValidFrom(LocalDate.now());
        newCard.setValidTo(LocalDate.now().plusYears(4));
        newCard.setProductName(oldCard.getProductName());
        newCard.setCardDesign(oldCard.getCardDesign());
        newCard.setCurrencyCode(oldCard.getCurrencyCode());
        newCard.setReissuedFromId(oldCard.getId());
        newCard.setStatus(CardStatus.NEW);
        newCard.setCreatedAt(LocalDateTime.now());

        CardStatus oldStatus = oldCard.getStatus();
        oldCard.setStatus(CardStatus.CLOSED);
        cardRepository.save(oldCard);
        publishStatusChange(oldCard, oldStatus);
        return cardMapper.toDto(cardRepository.save(newCard));
    }

    /** Помечает EXPIRED все активные карты с прошедшей датой окончания. */
    public int expireOverdueCards() {
        List<Card> overdue = cardRepository.findByStatusAndValidToBefore(CardStatus.ACTIVE, LocalDate.now());
        for (Card card : overdue) {
            card.setStatus(CardStatus.EXPIRED);
        }
        cardRepository.saveAll(overdue);
        for (Card card : overdue) {
            publishStatusChange(card, CardStatus.ACTIVE);
        }
        return overdue.size();
    }

    public CardDto createCard(CreateCardRequest request) {
        Card card = new Card();
        card.setClientId(request.getClientId());
        card.setPan(request.getPan());
        card.setCardHolderName(request.getCardHolderName());
        card.setCardType(request.getCardType());
        card.setPaymentSystem(request.getPaymentSystem());
        card.setValidFrom(request.getValidFrom());
        card.setValidTo(request.getValidTo());
        card.setProductName(request.getProductName());
        card.setCurrencyCode(resolveCurrency(request.getCurrencyCode(), request.getPaymentSystem()));
        card.setStatus(CardStatus.NEW);
        card.setCreatedAt(LocalDateTime.now());
        return cardMapper.toDto(cardRepository.save(card));
    }

    public CardDto updateCard(long id, UpdateCardRequest request) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        card.setProductName(request.getProductName());
        card.setValidTo(request.getValidTo());
        return cardMapper.toDto(cardRepository.save(card));
    }

    public void closeCard(long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
        if (card.getStatus() == CardStatus.CLOSED) {
            throw new CardOperationException("Карта " + id + " уже закрыта");
        }
        CardStatus oldStatus = card.getStatus();
        card.setStatus(CardStatus.CLOSED);
        cardRepository.save(card);
        publishStatusChange(card, oldStatus);
    }

    /** Валюта: переданная клиентом либо дефолт по платёжной системе. */
    private String resolveCurrency(String requested, PaymentSystem paymentSystem) {
        if (requested != null && !requested.isBlank()) {
            return requested;
        }
        return switch (paymentSystem) {
            case MIR -> "RUB";
            case VISA -> "USD";
            case MASTERCARD -> "EUR";
        };
    }

    private Card requireCard(long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
    }

    private void publishStatusChange(Card card, CardStatus oldStatus) {
        cardEventPublisher.publish(new CardStatusChangedEvent(
                card.getId(), oldStatus, card.getStatus(), LocalDateTime.now(), null));
    }
}
