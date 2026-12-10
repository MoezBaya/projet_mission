package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.LoginCommand;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "L'email est obligatoire") String email,
        @NotBlank(message = "Le mot de passe est obligatoire") String password) {

    public LoginCommand toCommand() {
        return new LoginCommand(email, password);
    }
}
