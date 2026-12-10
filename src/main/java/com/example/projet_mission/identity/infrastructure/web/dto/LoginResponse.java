package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.LoginResult;

public record LoginResponse(String token, Long id, String nom, String prenom, String email, String role) {

    public static LoginResponse from(LoginResult result) {
        var u = result.utilisateur();
        return new LoginResponse(result.token(), u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole().name());
    }
}
