package com.example.projet_mission.identity.application.command;

import com.example.projet_mission.identity.domain.model.Role;

/** {@code motDePasse} et {@code role} sont optionnels : null signifie « inchangé ». */
public record ModifierUtilisateurCommand(String nom, String prenom, String cin, String email,
                                         String telephone, String motDePasse, Role role) {
}
