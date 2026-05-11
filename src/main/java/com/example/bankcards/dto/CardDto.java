package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardDto {

    private Long id;
    private String maskedCardNumber;
    private String cardHolderName;
    private LocalDate expirationDate;
    private CardStatus status;
    private BigDecimal balance;
    private Long userId;
    private LocalDateTime createdAt;
}
