package com.example.projet_mission.chauffeur.application;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.identity.domain.model.Utilisateur;

/** Vue lecture : le profil chauffeur avec les informations d'identité de son compte. */
public record ChauffeurView(Chauffeur chauffeur, Utilisateur utilisateur) {
}
