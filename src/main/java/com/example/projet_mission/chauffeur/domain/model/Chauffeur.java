package com.example.projet_mission.chauffeur.domain.model;

import com.example.projet_mission.user.domain.model.Role;
import com.example.projet_mission.user.domain.model.Utilisateur;

import java.time.LocalDate;


public class Chauffeur extends Utilisateur {

    private String numeroPermis;
    private String categoriePermis;
    private LocalDate datePermis;
    private boolean disponibilite;

    @Override
    public Role getRole() {
        return Role.CHAUFFEUR;
    }

    // Getters / Setters
    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }

    public String getCategoriePermis() { return categoriePermis; }
    public void setCategoriePermis(String categoriePermis) { this.categoriePermis = categoriePermis; }

    public LocalDate getDatePermis() { return datePermis; }
    public void setDatePermis(LocalDate datePermis) { this.datePermis = datePermis; }

    public boolean isDisponibilite() { return disponibilite; }
    public void setDisponibilite(boolean disponibilite) { this.disponibilite = disponibilite; }
}
