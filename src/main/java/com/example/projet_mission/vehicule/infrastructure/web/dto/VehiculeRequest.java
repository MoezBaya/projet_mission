package com.example.projet_mission.vehicule.infrastructure.web.dto;

import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VehiculeRequest(
        @NotBlank(message = "L'immatriculation est obligatoire") @Size(max = 20) String immatriculation,
        @NotBlank(message = "La marque est obligatoire") @Size(max = 50) String marque,
        @NotBlank(message = "Le modèle est obligatoire") @Size(max = 50) String modele,
        @Min(value = 1, message = "La capacité doit être d'au moins 1 place") int capacite,
        @PositiveOrZero(message = "Le kilométrage ne peut pas être négatif") long kilometrage) {

    public VehiculeCommand toCommand() {
        return new VehiculeCommand(immatriculation, marque, modele, capacite, kilometrage);
    }
}
