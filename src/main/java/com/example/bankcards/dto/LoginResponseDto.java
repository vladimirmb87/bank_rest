package com.example.bankcards.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {

    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private String role;
}
