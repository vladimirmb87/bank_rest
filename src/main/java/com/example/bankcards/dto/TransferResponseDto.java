package com.example.bankcards.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferResponseDto {

    private boolean success;
    private String message;
    private String sourceCardNumber;
    private String targetCardNumber;
    private BigDecimal amount;
    private BigDecimal sourceCardNewBalance;
    private BigDecimal targetCardNewBalance;
    private LocalDateTime timestamp;
}
