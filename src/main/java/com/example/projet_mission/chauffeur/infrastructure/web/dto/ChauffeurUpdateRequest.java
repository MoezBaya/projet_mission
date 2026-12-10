package com.example.projet_mission.chauffeur.infrastructure.web.dto;

import com.example.projet_mission.chauffeur.application.command.ModifierChauffeurCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ChauffeurUpdateRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String prenom,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "\\+?\\d{8,15}", message = "Numéro de téléphone invalide") String telephone,
        @NotBlank(message = "Le numéro de permis est obligatoire") @Size(max = 30) String numeroPermis,
        @NotBlank(message = "La catégorie de permis est obligatoire") @Size(max = 10) String categoriePermis,
        @NotNull(message = "La date du permis est obligatoire") @Past(message = "La date du permis doit être passée") LocalDate datePermis) {

    public ModifierChauffeurCommand toCommand() {
        return new ModifierChauffeurCommand(nom, prenom, telephone, numeroPermis, categoriePermis, datePermis);
    }
}
