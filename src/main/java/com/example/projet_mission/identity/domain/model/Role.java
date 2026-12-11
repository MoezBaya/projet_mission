package com.example.projet_mission.identity.domain.model;

public enum Role {
    DIRECTEUR,
    DIRECTEUR_LOGISTIQUE,
    CHEF_DE_PARC,
    CHAUFFEUR;

    public boolean estPersonnel() {
        return this != CHAUFFEUR;
    }
}
