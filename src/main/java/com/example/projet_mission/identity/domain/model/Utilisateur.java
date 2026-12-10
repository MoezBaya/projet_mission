package com.example.projet_mission.identity.domain.model;

import lombok.Getter;
import lombok.Setter;

/**
 * Profil d'un compte utilisateur. Modele de domaine pur : aucune dependance JPA,
 * Spring ou Jackson.
 *
 * Le hash du mot de passe ne fait PAS partie de ce modele : il vit dans
 * IdentifiantsCompte, qui n'est jamais expose par un controleur. Un profil
 * ne peut donc pas fuiter un hash de mot de passe par serialisation.
 */
@Getter
@Setter
public class Utilisateur {

    private Long id;
    private String nom;
    private String prenom;
    private String cin;
    private String email;
    private String telephone;
    private Role role;

    public void mettreAJourProfil(String nom, String prenom, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }
}
