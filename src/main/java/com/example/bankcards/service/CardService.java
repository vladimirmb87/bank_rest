package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CardRequestDto;
import com.example.bankcards.dto.CardStatusUpdateDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UnauthorizedException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberEncryptionUtil;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.util.CardNumberMaskingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberEncryptionUtil encryptionUtil;
    private final CardNumberMaskingUtil maskingUtil;
    private final CardNumberGenerator cardNumberGenerator;

    @Transactional
    public CardDto createCard(Long userId, CardRequestDto requestDto, boolean isAdmin) {
        log.info("Creating card for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        String cardNumber;
        if (requestDto.getCardNumber() != null && !requestDto.getCardNumber().isEmpty()) {
            if (!cardNumberGenerator.isValidCardNumber(requestDto.getCardNumber())) {
                throw new BusinessException("Invalid card number");
            }
            cardNumber = requestDto.getCardNumber();
        } else {
            cardNumber = cardNumberGenerator.generateCardNumber();
        }

        String encryptedCardNumber = encryptionUtil.encrypt(cardNumber);

        if (cardRepository.existsByEncryptedCardNumber(encryptedCardNumber)) {
            throw new BusinessException("Card with this number already exists");
        }

        String maskedCardNumber = maskingUtil.maskCardNumber(cardNumber);

        LocalDate expirationDate = parseExpirationDate(requestDto.getExpirationDate());

        Card card = Card.builder()
                .encryptedCardNumber(encryptedCardNumber)
                .maskedCardNumber(maskedCardNumber)
                .cardHolderName(requestDto.getCardHolderName())
                .expirationDate(expirationDate)
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .user(user)
                .build();

        Card savedCard = cardRepository.save(card);
        log.info("Card created successfully with id: {} for user: {}", savedCard.getId(), userId);

        return mapToDto(savedCard);
    }

    @Transactional(readOnly = true)
    public CardDto getCardById(Long cardId, Long userId, boolean isAdmin) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (!isAdmin && !card.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only view your own cards");
        }

        return mapToDto(card);
    }

    @Transactional(readOnly = true)
    public List<CardDto> getUserCards(Long userId) {
        return cardRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<CardDto> getUserCards(Long userId, Pageable pageable) {
        return cardRepository.findByUserId(userId, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<CardDto> getUserCardsByStatus(Long userId, CardStatus status, Pageable pageable) {
        return cardRepository.findByUserIdAndStatus(userId, status, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public List<CardDto> getAllCards() {
        return cardRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<CardDto> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public BigDecimal getCardBalance(Long cardId, Long userId, boolean isAdmin) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (!isAdmin && !card.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only view your own card balance");
        }

        return card.getBalance();
    }

    @Transactional
    public CardDto updateCardStatus(Long cardId, CardStatusUpdateDto statusUpdateDto, Long userId, boolean isAdmin) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (!isAdmin && !card.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own cards");
        }

        CardStatus newStatus = statusUpdateDto.getStatus();

        if (!isAdmin && newStatus != CardStatus.BLOCKED) {
            throw new BusinessException("Users can only block their cards. Contact admin for other status changes.");
        }

        if (newStatus == CardStatus.EXPIRED && card.getExpirationDate().isAfter(LocalDate.now())) {
            throw new BusinessException("Card cannot be marked as expired before its expiration date");
        }

        card.setStatus(newStatus);
        Card updatedCard = cardRepository.save(card);
        log.info("Card status updated to {} for card id: {}", newStatus, cardId);

        return mapToDto(updatedCard);
    }

    @Transactional
    public void deleteCard(Long cardId, boolean isAdmin) {
        if (!isAdmin) {
            throw new UnauthorizedException("Only admins can delete cards");
        }

        if (!cardRepository.existsById(cardId)) {
            throw new ResourceNotFoundException("Card not found with id: " + cardId);
        }

        cardRepository.deleteById(cardId);
        log.info("Card deleted with id: {}", cardId);
    }

    @Transactional
    public CardDto activateCard(Long cardId, boolean isAdmin) {
        if (!isAdmin) {
            throw new UnauthorizedException("Only admins can activate cards");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (card.getExpirationDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot activate expired card");
        }

        card.setStatus(CardStatus.ACTIVE);
        Card updatedCard = cardRepository.save(card);
        log.info("Card activated with id: {}", cardId);

        return mapToDto(updatedCard);
    }

    @Transactional
    public CardDto blockCard(Long cardId, Long userId, boolean isAdmin) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (!isAdmin && !card.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only block your own cards");
        }

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BusinessException("Card is already blocked");
        }

        card.setStatus(CardStatus.BLOCKED);
        Card updatedCard = cardRepository.save(card);
        log.info("Card blocked with id: {}", cardId);

        return mapToDto(updatedCard);
    }

    private CardDto mapToDto(Card card) {
        return CardDto.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .cardHolderName(card.getCardHolderName())
                .expirationDate(card.getExpirationDate())
                .status(card.getStatus())
                .balance(card.getBalance())
                .userId(card.getUser().getId())
                .createdAt(card.getCreatedAt())
                .build();
    }

    private LocalDate parseExpirationDate(String expirationDate) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            LocalDate date = LocalDate.parse("01/" + expirationDate, DateTimeFormatter.ofPattern("dd/MM/yy"));
            return date.withDayOfMonth(date.lengthOfMonth());
        } catch (Exception e) {
            throw new BusinessException("Invalid expiration date format. Use MM/YY");
        }
    }
}
