package com.example.projet_mission.vehicule.infrastructure.web.dto;

import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import jakarta.validation.constraints.NotNull;

public record StatutVehiculeRequest(@NotNull(message = "Le statut est obligatoire") StatutVehicule statut) {
}
