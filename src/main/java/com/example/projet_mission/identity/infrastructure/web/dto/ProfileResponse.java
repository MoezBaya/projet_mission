package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.domain.model.Utilisateur;

public record ProfileResponse(Long id, String nom, String prenom, String email, String telephone, String role) {

    public static ProfileResponse from(Utilisateur u) {
        return new ProfileResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getTelephone(), u.getRole().name());
    }
}
