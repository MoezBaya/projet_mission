package com.example.projet_mission.identity.domain.model;

import lombok.Getter;
import lombok.Setter;

/** Compte utilisateur. Modèle de domaine pur : aucune dépendance JPA ni Spring. */
@Getter
@Setter
public class Utilisateur {

    private Long id;
    private String nom;
    private String prenom;
    private String cin;
    private String email;
    private String telephone;
    private String motDePasse;
    private Role role;

    public void mettreAJourProfil(String nom, String prenom, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }
}
