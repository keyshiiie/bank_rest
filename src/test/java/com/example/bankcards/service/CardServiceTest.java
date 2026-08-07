package com.example.bankcards.service;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EncryptionUtil encryptionUtil;

    @InjectMocks
    private CardService cardService;

    private User admin;
    private User user;
    private Card card;
    private Card savedCard;

    @BeforeEach
    void setUp() {
        admin = new User("admin", "admin", Role.ADMIN);
        admin.setId(1L);

        user = new User("user", "user", Role.USER);
        user.setId(2L);

        card = new Card();
        card.setId(1L);
        card.setCardNumber("encrypted123");
        card.setOwner(user);
        card.setExpiryDate(LocalDate.of(2028, 12, 31));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(1000.50));

        savedCard = new Card();
        savedCard.setId(1L);
        savedCard.setCardNumber("encrypted123");
        savedCard.setOwner(user);
        savedCard.setExpiryDate(LocalDate.of(2028, 12, 31));
        savedCard.setStatus(CardStatus.ACTIVE);
        savedCard.setBalance(BigDecimal.valueOf(1000.50));
    }

    @Test
    void createCard_shouldCreateCard_whenAdmin() throws Exception {
        CardRequest request = new CardRequest();
        request.setCardNumber("1234567812345678");
        request.setExpiryDate(LocalDate.of(2028, 12, 31));
        request.setBalance(BigDecimal.valueOf(500.00));
        request.setUserId(2L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(encryptionUtil.encrypt("1234567812345678")).thenReturn("encrypted123");
        when(encryptionUtil.decrypt("encrypted123")).thenReturn("1234567812345678");
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardResponse response = cardService.createCard(request, admin);

        assertNotNull(response);
        assertEquals("**** **** **** 5678", response.getCardNumber());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void createCard_shouldThrowException_whenNotAdmin() {
        CardRequest request = new CardRequest();
        request.setUserId(2L);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.createCard(request, user));

        assertEquals("You're not admin!", exception.getMessage());
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void blockCard_shouldBlockCard_whenUserIsOwner() throws Exception {
        savedCard.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(encryptionUtil.decrypt("encrypted123")).thenReturn("1234567812345678");
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardResponse response = cardService.blockCard(1L, user);

        assertEquals(CardStatus.BLOCKED, response.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void blockCard_shouldThrowException_whenNotOwner() {
        User anotherUser = new User("other", "other", Role.USER);
        anotherUser.setId(3L);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.blockCard(1L, anotherUser));

        assertEquals("You can only block your own cards!", exception.getMessage());
    }

    @Test
    void blockCard_shouldThrowException_whenAlreadyBlocked() {
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.blockCard(1L, user));

        assertEquals("Card is already blocked!", exception.getMessage());
    }

    @Test
    void activateCard_shouldActivateCard_whenAdmin() throws Exception {
        card.setStatus(CardStatus.BLOCKED);
        savedCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(encryptionUtil.decrypt("encrypted123")).thenReturn("1234567812345678");
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardResponse response = cardService.activateCard(1L, admin);

        assertEquals(CardStatus.ACTIVE, response.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void activateCard_shouldThrowException_whenNotAdmin() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.activateCard(1L, user));

        assertEquals("You're not admin!", exception.getMessage());
    }

    @Test
    void getCardBalance_shouldReturnBalance_whenUserIsOwner() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        BigDecimal balance = cardService.getCardBalance(1L, user);

        assertEquals(BigDecimal.valueOf(1000.50), balance);
    }

    @Test
    void getCardBalance_shouldThrowException_whenNotOwner() {
        User anotherUser = new User("other", "other", Role.USER);
        anotherUser.setId(3L);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.getCardBalance(1L, anotherUser));

        assertEquals("You can only view your own cards!", exception.getMessage());
    }
}