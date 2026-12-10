package com.example.projet_mission.vehicule.infrastructure.web.dto;

import com.example.projet_mission.vehicule.domain.model.Vehicule;

public record VehiculeResponse(Long id, String immatriculation, String marque, String modele,
                               int capacite, long kilometrage, String statut) {

    public static VehiculeResponse from(Vehicule v) {
        return new VehiculeResponse(v.getId(), v.getImmatriculation(), v.getMarque(), v.getModele(),
                v.getCapacite(), v.getKilometrage(), v.getStatut().name());
    }
}
