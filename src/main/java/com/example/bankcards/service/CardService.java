package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardMaskUtil;
import com.example.bankcards.util.EncryptionUtil;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
public class CardService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private  final EncryptionUtil encryptionUtil;

    public CardService(CardRepository cardRepository,
                       UserRepository userRepository,
                       EncryptionUtil encryptionUtil){
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.encryptionUtil = encryptionUtil;
    }

    @Transactional
    public CardResponse createCard(CardRequest request, User admin){
        if(admin.getRole() != Role.ADMIN){
            throw new RuntimeException("You're not admin!");
        }

        User owner = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        String encryptedCardNumber;
        try{
            encryptedCardNumber = encryptionUtil.encrypt(request.getCardNumber());
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt card number: " + e.getMessage());
        }

        Card card = new Card();
        card.setCardNumber(encryptedCardNumber);
        card.setOwner(owner);
        card.setExpiryDate(request.getExpiryDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(request.getBalance());

        Card savedCard = cardRepository.save(card);
        return convertToResponse(savedCard);
    }

    public Page<CardResponse> getUserCards(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Card> cards = cardRepository.findByOwner(user, pageable);
        return cards.map(this::convertToResponse);
    }

    public Page<CardResponse> getAllCards(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        Page<Card> cards = cardRepository.findAll(pageable);
        return cards.map(this::convertToResponse);
    }

    @Transactional
    public CardResponse blockCard(Long cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found."));

        if(user.getRole() != Role.ADMIN) {
            if (!card.getOwner().getId().equals(user.getId())) {
                    throw new RuntimeException("You can only block your own cards!");
            }
        }

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new RuntimeException("Card is already blocked!");
        }

        card.setStatus(CardStatus.BLOCKED);
        Card savedCard = cardRepository.save(card);
        return convertToResponse(savedCard);
    }

    @Transactional
    public CardResponse activateCard(Long cardId, User admin){
        if(admin.getRole() != Role.ADMIN){
            throw new RuntimeException("You're not admin!");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found!"));
        if(card.getStatus() == CardStatus.ACTIVE){
            throw new RuntimeException("Card is already active!");
        }

        card.setStatus(CardStatus.ACTIVE);
        Card savedCard = cardRepository.save(card);
        return convertToResponse(savedCard);
    }

    @Transactional
    public CardResponse deleteCard(Long cardId, User admin){
        if(admin.getRole() != Role.ADMIN){
            throw new RuntimeException("You're not admin!");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found!"));

        card.setStatus(CardStatus.DELETED);
        Card savedCard = cardRepository.save(card);
        return convertToResponse(savedCard);
    }

    public CardResponse getCardById(Long cardId, User user){
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found!"));
        if(user.getRole() != Role.ADMIN){
            if (!card.getOwner().getId().equals(user.getId())) {
                throw new RuntimeException("You can check your own cards!");
            }
        }
        return convertToResponse(card);
    }

    public BigDecimal getCardBalance(Long cardId, User user){
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found!"));
        if(user.getRole() != Role.ADMIN){
            if (!card.getOwner().getId().equals(user.getId())) {
                throw new RuntimeException("You can only view your own cards!");
            }
        }
        return card.getBalance();
    }

    private CardResponse convertToResponse(Card card) {
        try {
            String decryptedCardNumber = encryptionUtil.decrypt(card.getCardNumber());
            String maskedCardNumber = CardMaskUtil.maskCardNumber(decryptedCardNumber);

            return new CardResponse(
                    card.getId(),
                    maskedCardNumber,
                    card.getOwner().getUsername(),
                    card.getOwner().getId(),
                    card.getExpiryDate(),
                    card.getStatus(),
                    card.getBalance()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt card number: " + e.getMessage());
        }
    }


}
