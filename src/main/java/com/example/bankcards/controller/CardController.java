package com.example.bankcards.controller;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("api/")
public class CardController {
    private final CardService cardService;
    private final AuthService authService;
    public  CardController(CardService cardService,
                           AuthService authService){
        this.cardService = cardService;
        this.authService = authService;
    }

    @PostMapping("/cards")
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CardRequest request) {
        User admin = authService.getCurrentUser();
        CardResponse response = cardService.createCard(request, admin);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/cards")
    public ResponseEntity<Page<CardResponse>> getUserCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = authService.getCurrentUser();
        Page<CardResponse> cards = cardService.getUserCards(user, page, size);
        return ResponseEntity.ok(cards);
    }


    @GetMapping("/admin/cards")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<CardResponse> cards = cardService.getAllCards(page, size);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/cards/{id}")
    public ResponseEntity<CardResponse> getCardById(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        CardResponse response = cardService.getCardById(id, user);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/cards/{id}/block")
    public ResponseEntity<CardResponse> blockCard(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        CardResponse response = cardService.blockCard(id, user);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/admin/cards/{id}/activate")
    public ResponseEntity<CardResponse> activateCard(@PathVariable Long id) {
        User admin = authService.getCurrentUser();
        CardResponse response = cardService.activateCard(id, admin);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/cards/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        User admin = authService.getCurrentUser();
        cardService.deleteCard(id, admin);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cards/{id}/balance")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        BigDecimal balance = cardService.getCardBalance(id, user);
        return ResponseEntity.ok(balance);
    }
}
