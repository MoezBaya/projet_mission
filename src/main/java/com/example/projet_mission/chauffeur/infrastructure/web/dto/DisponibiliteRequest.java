package com.example.projet_mission.chauffeur.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record DisponibiliteRequest(@NotNull(message = "La disponibilité est obligatoire") Boolean disponible) {
}
