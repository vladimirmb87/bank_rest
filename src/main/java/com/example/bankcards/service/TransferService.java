package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.dto.TransferResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final CardRepository cardRepository;

    @Transactional
    public TransferResponseDto transferBetweenOwnCards(TransferRequestDto requestDto, Long userId) {
        log.info("Initiating transfer of {} from card {} to card {} for user {}",
                requestDto.getAmount(), requestDto.getSourceCardId(), requestDto.getTargetCardId(), userId);

        if (requestDto.getSourceCardId().equals(requestDto.getTargetCardId())) {
            throw new BusinessException("Source and target cards cannot be the same");
        }

        if (requestDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transfer amount must be positive");
        }

        Card sourceCard = cardRepository.findByIdAndUserId(requestDto.getSourceCardId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Source card not found or does not belong to user"));

        Card targetCard = cardRepository.findByIdAndUserId(requestDto.getTargetCardId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target card not found or does not belong to user"));

        validateCardForTransfer(sourceCard, "Source");
        validateCardForTransfer(targetCard, "Target");

        if (sourceCard.getBalance().compareTo(requestDto.getAmount()) < 0) {
            throw new BusinessException("Insufficient funds on source card");
        }

        sourceCard.setBalance(sourceCard.getBalance().subtract(requestDto.getAmount()));
        targetCard.setBalance(targetCard.getBalance().add(requestDto.getAmount()));

        cardRepository.save(sourceCard);
        cardRepository.save(targetCard);

        log.info("Transfer completed successfully. Amount: {} from card {} to card {}",
                requestDto.getAmount(), sourceCard.getId(), targetCard.getId());

        return TransferResponseDto.builder()
                .success(true)
                .message("Transfer completed successfully")
                .sourceCardNumber(sourceCard.getMaskedCardNumber())
                .targetCardNumber(targetCard.getMaskedCardNumber())
                .amount(requestDto.getAmount())
                .sourceCardNewBalance(sourceCard.getBalance())
                .targetCardNewBalance(targetCard.getBalance())
                .timestamp(LocalDateTime.now())
                .build();
    }

    private void validateCardForTransfer(Card card, String cardType) {
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BusinessException(cardType + " card is blocked");
        }

        if (card.getStatus() == CardStatus.EXPIRED || card.getExpirationDate().isBefore(LocalDate.now())) {
            throw new BusinessException(cardType + " card is expired");
        }

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException(cardType + " card is not active");
        }
    }
}
