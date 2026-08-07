package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private TransferService transferService;

    private User user;
    private Card fromCard;
    private Card toCard;

    @BeforeEach
    void setUp() {
        user = new User("user", "user", Role.USER);
        user.setId(1L);

        fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setOwner(user);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(500.00));
        fromCard.setExpiryDate(LocalDate.of(2028, 12, 31));

        toCard = new Card();
        toCard.setId(2L);
        toCard.setOwner(user);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(100.00));
        toCard.setExpiryDate(LocalDate.of(2028, 12, 31));
    }

    @Test
    void transfer_shouldTransferMoneySuccessfully() {
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        transferService.transfer(request, user);

        assertEquals(BigDecimal.valueOf(400.00), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(200.00), toCard.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transfer_shouldThrowException_whenFromCardNotFound() {
        TransferRequest request = new TransferRequest(99L, 2L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("From card not found.", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenToCardNotFound() {
        TransferRequest request = new TransferRequest(1L, 99L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("To card not found.", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenCardsBelongToDifferentUsers() {
        User anotherUser = new User("other", "other", Role.USER);
        anotherUser.setId(2L);
        toCard.setOwner(anotherUser);

        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("Both cards must belong to you!", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenFromCardNotActive() {
        fromCard.setStatus(CardStatus.BLOCKED);

        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("Both cards must be active!", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenInsufficientFunds() {
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(600.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("Insufficient funds!", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenAmountIsZero() {
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.ZERO);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("Amount must be greater than zero!", exception.getMessage());
    }

    @Test
    void transfer_shouldThrowException_whenSameCard() {
        TransferRequest request = new TransferRequest(1L, 1L, BigDecimal.valueOf(100.00));

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transfer(request, user));

        assertEquals("Cannot transfer to the same card!", exception.getMessage());
    }
}