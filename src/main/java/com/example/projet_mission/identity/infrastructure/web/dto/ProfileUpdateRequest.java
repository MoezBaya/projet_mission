package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.ModifierProfileCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String prenom,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "\\+?\\d{8,15}", message = "Numéro de téléphone invalide") String telephone) {

    public ModifierProfileCommand toCommand() {
        return new ModifierProfileCommand(nom, prenom, telephone);
    }
}
