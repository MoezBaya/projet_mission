package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.application.command.LoginResult;
import com.example.projet_mission.identity.domain.model.SessionTokens;

public record LoginResponse(String accessToken,
                             String refreshToken,
                             String tokenType,
                             long expiresIn,
                             long refreshExpiresIn,
                             Long id,
                             String nom,
                             String prenom,
                             String email,
                             String role) {

    public static LoginResponse from(LoginResult result) {
        var u = result.utilisateur();
        var t = result.tokens();
        return new LoginResponse(t.accessToken(), t.refreshToken(), t.tokenType(),
                t.expiresIn(), t.refreshExpiresIn(),
                u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole().name());
    }

    public static LoginResponse from(SessionTokens tokens) {
        return new LoginResponse(tokens.accessToken(), tokens.refreshToken(), tokens.tokenType(),
                tokens.expiresIn(), tokens.refreshExpiresIn(),
                null, null, null, null, null);
    }
}
