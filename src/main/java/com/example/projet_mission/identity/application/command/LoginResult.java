package com.example.projet_mission.identity.application.command;

import com.example.projet_mission.identity.domain.model.Utilisateur;

public record LoginResult(String token, Utilisateur utilisateur) {
}
