package com.example.projet_mission.identity.application.command;

public record ChangePasswordCommand(String ancienMotDePasse, String nouveauMotDePasse, String confirmation) {
}
