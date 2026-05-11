package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.dto.TransferResponseDto;
import com.example.bankcards.security.CurrentUser;
import com.example.bankcards.service.TransferService;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Card transfer APIs")
@SecurityRequirement(name = "bearer-jwt")
public class TransferController {

    private final TransferService transferService;
    private final UserService userService;

    @PostMapping
    @Operation(summary = "Transfer between own cards", description = "Transfer money between cards of the authenticated user")
    public ResponseEntity<TransferResponseDto> transferBetweenOwnCards(
            @CurrentUser UserDetails userDetails,
            @Valid @RequestBody TransferRequestDto requestDto) {
        Long userId = userService.getUserByUsername(userDetails.getUsername()).getId();
        return ResponseEntity.ok(transferService.transferBetweenOwnCards(requestDto, userId));
    }
}
