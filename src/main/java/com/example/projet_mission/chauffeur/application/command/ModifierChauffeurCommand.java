package com.example.projet_mission.chauffeur.application.command;

import java.time.LocalDate;

public record ModifierChauffeurCommand(String nom, String prenom, String telephone,
                                       String numeroPermis, String categoriePermis, LocalDate datePermis) {
}
