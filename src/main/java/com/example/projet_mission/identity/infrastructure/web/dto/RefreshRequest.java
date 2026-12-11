package com.example.projet_mission.identity.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "Le jeton de rafraichissement est obligatoire") String refreshToken) {
}
