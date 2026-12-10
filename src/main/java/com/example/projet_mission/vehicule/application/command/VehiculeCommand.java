package com.example.projet_mission.vehicule.application.command;

/** Données descriptives d'un véhicule, utilisées à la création comme à la modification. */
public record VehiculeCommand(String immatriculation, String marque, String modele, int capacite, long kilometrage) {
}
