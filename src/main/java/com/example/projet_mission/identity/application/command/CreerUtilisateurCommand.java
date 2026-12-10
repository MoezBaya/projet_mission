package com.example.projet_mission.identity.application.command;

import com.example.projet_mission.identity.domain.model.Role;

public record CreerUtilisateurCommand(String nom, String prenom, String cin, String email,
                                      String telephone, String motDePasse, Role role) {
}
