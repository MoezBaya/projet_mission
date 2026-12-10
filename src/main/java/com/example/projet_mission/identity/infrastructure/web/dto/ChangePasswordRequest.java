package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.ChangePasswordCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "L'ancien mot de passe est obligatoire") String ancienPassword,
        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères") String nouveauPassword,
        @NotBlank(message = "La confirmation est obligatoire") String confirmationPassword) {

    public ChangePasswordCommand toCommand() {
        return new ChangePasswordCommand(ancienPassword, nouveauPassword, confirmationPassword);
    }
}
