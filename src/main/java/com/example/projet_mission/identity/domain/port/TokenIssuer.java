package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.Utilisateur;

/** Émission d'un jeton d'accès pour un utilisateur authentifié. */
public interface TokenIssuer {

    String emettre(Utilisateur utilisateur);
}
