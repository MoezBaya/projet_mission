package com.example.projet_mission.identity.domain.model;

public enum Role {
    DIRECTEUR,
    DIRECTEUR_LOGISTIQUE,
    CHEF_DE_PARC,
    CHAUFFEUR;

    /** Tout rôle autre que chauffeur appartient au personnel administratif. */
    public boolean estPersonnel() {
        return this != CHAUFFEUR;
    }
}
