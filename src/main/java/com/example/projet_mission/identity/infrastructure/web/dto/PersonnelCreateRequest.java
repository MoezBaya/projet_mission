package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.CreerUtilisateurCommand;
import com.example.projet_mission.identity.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonnelCreateRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String prenom,
        @NotBlank(message = "Le CIN est obligatoire")
        @Pattern(regexp = "\\d{8}", message = "Le CIN doit contenir 8 chiffres") String cin,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150) String email,
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "\\+?\\d{8,15}", message = "Numéro de téléphone invalide") String telephone,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères") String motDePasse,
        @NotNull(message = "Le rôle est obligatoire") Role role) {

    public CreerUtilisateurCommand toCommand() {
        return new CreerUtilisateurCommand(nom, prenom, cin, email, telephone, motDePasse, role);
    }
}
