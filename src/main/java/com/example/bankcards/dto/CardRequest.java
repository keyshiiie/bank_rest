package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CardRequest {
    @NotNull(message = "Card number is required")
    private String cardNumber;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @PositiveOrZero(message = "Balance must be positive or zero")
    private BigDecimal balance;

    private Long userId;

    public CardRequest(){

    }

    public CardRequest(String cardNumber,
                       LocalDate expiryDate,
                       BigDecimal balance,
                       Long userId) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.balance = balance;
        this.userId = userId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
