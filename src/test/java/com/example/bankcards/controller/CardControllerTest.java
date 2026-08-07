package com.example.bankcards.controller;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
@AutoConfigureMockMvc(addFilters = false)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CardService cardService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_shouldReturnCreated_whenAdmin() throws Exception {
        CardRequest request = new CardRequest();
        request.setCardNumber("1234567812345678");
        request.setExpiryDate(LocalDate.of(2028, 12, 31));
        request.setBalance(BigDecimal.valueOf(1000.50));
        request.setUserId(1L);

        CardResponse response = new CardResponse(
                1L,
                "**** **** **** 5678",
                "user",
                1L,
                LocalDate.of(2028, 12, 31),
                CardStatus.ACTIVE,
                BigDecimal.valueOf(1000.50)
        );

        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.createCard(any(CardRequest.class), any(User.class))).thenReturn(response);

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardNumber").value("**** **** **** 5678"))
                .andExpect(jsonPath("$.balance").value(1000.50));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUserCards_shouldReturnPageOfCards() throws Exception {
        CardResponse response = new CardResponse(
                1L,
                "**** **** **** 5678",
                "user",
                1L,
                LocalDate.of(2028, 12, 31),
                CardStatus.ACTIVE,
                BigDecimal.valueOf(1000.50)
        );

        Page<CardResponse> page = new PageImpl<>(List.of(response));

        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.getUserCards(any(User.class), anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/api/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cardNumber").value("**** **** **** 5678"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(roles = "USER")
    void blockCard_shouldReturnOk_whenUserOwnsCard() throws Exception {
        CardResponse response = new CardResponse(
                1L,
                "**** **** **** 5678",
                "user",
                1L,
                LocalDate.of(2028, 12, 31),
                CardStatus.BLOCKED,
                BigDecimal.valueOf(1000.50)
        );

        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.blockCard(anyLong(), any(User.class))).thenReturn(response);

        mockMvc.perform(patch("/api/cards/1/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCardBalance_shouldReturnBalance() throws Exception {
        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.getCardBalance(anyLong(), any(User.class))).thenReturn(BigDecimal.valueOf(1000.50));

        mockMvc.perform(get("/api/cards/1/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("1000.5"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void activateCard_shouldReturnOk_whenAdmin() throws Exception {
        CardResponse response = new CardResponse(
                1L,
                "**** **** **** 5678",
                "user",
                1L,
                LocalDate.of(2028, 12, 31),
                CardStatus.ACTIVE,
                BigDecimal.valueOf(1000.50)
        );

        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.activateCard(anyLong(), any(User.class))).thenReturn(response);

        mockMvc.perform(patch("/api/admin/cards/1/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCard_shouldReturnNoContent_whenAdmin() throws Exception {
        when(authService.getCurrentUser()).thenReturn(new User());
        when(cardService.deleteCard(anyLong(), any(User.class))).thenReturn(null);

        mockMvc.perform(delete("/api/admin/cards/1"))
                .andExpect(status().isNoContent());
    }
}