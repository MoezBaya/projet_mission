package com.example.projet_mission.identity.infrastructure.web.dto;

import com.example.projet_mission.identity.domain.model.Utilisateur;

public record PersonnelResponse(Long id, String nom, String prenom, String cin, String email,
                                String telephone, String role) {

    public static PersonnelResponse from(Utilisateur u) {
        return new PersonnelResponse(u.getId(), u.getNom(), u.getPrenom(), u.getCin(),
                u.getEmail(), u.getTelephone(), u.getRole().name());
    }
}
