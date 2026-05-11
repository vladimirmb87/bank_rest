package com.example.bankcards.util;

import org.springframework.stereotype.Component;

@Component
public class CardNumberMaskingUtil {

    private static final String MASK_PATTERN = "**** **** **** %s";

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            throw new IllegalArgumentException("Card number must be 16 digits");
        }
        String lastFour = cardNumber.substring(12);
        return String.format(MASK_PATTERN, lastFour);
    }

    public String getLastFourDigits(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            throw new IllegalArgumentException("Card number must be 16 digits");
        }
        return cardNumber.substring(12);
    }
}
