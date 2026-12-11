package com.example.projet_mission.identity.domain.model;


public record IdentifiantsCompte(Long utilisateurId,
                                 String email,
                                 String hashMotDePasse,
                                 Role role) {
}
