package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CardRequestDto;
import com.example.bankcards.dto.CardStatusUpdateDto;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.security.CurrentUser;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Card management APIs")
@SecurityRequirement(name = "bearer-jwt")
public class CardController {

    private final CardService cardService;
    private final UserService userService;

    private boolean isAdmin(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
    }

    @PostMapping
    @Operation(summary = "Create card", description = "Create a new card for the authenticated user")
    public ResponseEntity<CardDto> createCard(
            @CurrentUser UserDetails userDetails,
            @Valid @RequestBody CardRequestDto requestDto) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        boolean isAdmin = isAdmin(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cardService.createCard(userId, requestDto, isAdmin));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my cards", description = "Get all cards of the authenticated user")
    public ResponseEntity<List<CardDto>> getMyCards(@CurrentUser UserDetails userDetails) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        return ResponseEntity.ok(cardService.getUserCards(userId));
    }

    @GetMapping("/my/paged")
    @Operation(summary = "Get my cards (paged)", description = "Get paginated list of authenticated user's cards")
    public ResponseEntity<Page<CardDto>> getMyCardsPaged(
            @CurrentUser UserDetails userDetails,
            @Parameter(hidden = true) Pageable pageable) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        return ResponseEntity.ok(cardService.getUserCards(userId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get card by ID")
    public ResponseEntity<CardDto> getCardById(
            @CurrentUser UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        boolean isAdmin = isAdmin(userDetails);
        return ResponseEntity.ok(cardService.getCardById(id, userId, isAdmin));
    }

    @GetMapping
    @Operation(summary = "Get all cards", description = "Get all cards (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CardDto>> getAllCards() {
        return ResponseEntity.ok(cardService.getAllCards());
    }

    @GetMapping("/paged")
    @Operation(summary = "Get all cards (paged)", description = "Get paginated list of all cards (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardDto>> getAllCardsPaged(
            @Parameter(hidden = true) Pageable pageable) {
        return ResponseEntity.ok(cardService.getAllCards(pageable));
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get card balance")
    public ResponseEntity<BigDecimal> getCardBalance(
            @CurrentUser UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        boolean isAdmin = isAdmin(userDetails);
        return ResponseEntity.ok(cardService.getCardBalance(id, userId, isAdmin));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update card status")
    public ResponseEntity<CardDto> updateCardStatus(
            @CurrentUser UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody CardStatusUpdateDto statusUpdateDto) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        boolean isAdmin = isAdmin(userDetails);
        return ResponseEntity.ok(cardService.updateCardStatus(id, statusUpdateDto, userId, isAdmin));
    }

    @PostMapping("/{id}/block")
    @Operation(summary = "Block card", description = "Block a card (User can block their own, Admin can block any)")
    public ResponseEntity<CardDto> blockCard(
            @CurrentUser UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        boolean isAdmin = isAdmin(userDetails);
        return ResponseEntity.ok(cardService.blockCard(id, userId, isAdmin));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate card", description = "Activate a blocked card (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardDto> activateCard(
            @PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id, true));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete card", description = "Delete a card (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id, true);
        return ResponseEntity.noContent().build();
    }
}
