package com.example.bankcards;

import com.example.bankcards.util.CardMaskUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardMaskUtilTest {

    @Test
    void maskCardNumber_shouldMaskCorrectly() {
        String cardNumber = "1234567812345678";
        String masked = CardMaskUtil.maskCardNumber(cardNumber);
        assertEquals("**** **** **** 5678", masked);
    }

    @Test
    void maskCardNumber_shouldHandleShortNumber() {
        String cardNumber = "1234";
        String masked = CardMaskUtil.maskCardNumber(cardNumber);
        assertEquals("**** **** **** 1234", masked);
    }

    @Test
    void maskCardNumber_shouldHandleNull() {
        String masked = CardMaskUtil.maskCardNumber(null);
        assertEquals("**** **** **** ****", masked);
    }

    @Test
    void cleanCardNumber_shouldRemoveSpaces() {
        String cardNumber = "1234 5678 9012 3456";
        String cleaned = CardMaskUtil.cleanCardNumber(cardNumber);
        assertEquals("1234567890123456", cleaned);
    }
}