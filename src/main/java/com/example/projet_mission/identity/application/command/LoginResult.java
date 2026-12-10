package com.example.projet_mission.identity.application.command;

import com.example.projet_mission.identity.domain.model.SessionTokens;
import com.example.projet_mission.identity.domain.model.Utilisateur;

/** Resultat d'une authentification reussie : jetons et profil du compte. */
public record LoginResult(SessionTokens tokens, Utilisateur utilisateur) {
}
