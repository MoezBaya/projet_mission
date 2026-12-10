package com.example.projet_mission.chauffeur.infrastructure.web.dto;

import com.example.projet_mission.chauffeur.application.ChauffeurView;

import java.time.LocalDate;

public record ChauffeurResponse(Long id, Long utilisateurId, String nom, String prenom, String cin, String email,
                                String telephone, String numeroPermis, String categoriePermis,
                                LocalDate datePermis, boolean disponible) {

    public static ChauffeurResponse from(ChauffeurView vue) {
        var c = vue.chauffeur();
        var u = vue.utilisateur();
        return new ChauffeurResponse(c.getId(), u.getId(), u.getNom(), u.getPrenom(), u.getCin(), u.getEmail(),
                u.getTelephone(), c.getNumeroPermis(), c.getCategoriePermis(), c.getDatePermis(), c.isDisponible());
    }
}
