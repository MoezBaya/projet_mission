package com.example.projet_mission.chauffeur.application.command;

import java.time.LocalDate;

public record CreerChauffeurCommand(String nom, String prenom, String cin, String email, String telephone,
                                    String motDePasse, String numeroPermis, String categoriePermis,
                                    LocalDate datePermis) {
}
