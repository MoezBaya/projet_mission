package com.example.projet_mission.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UtilisateurRequest {
    private String email;
    private String password;
    private String nom;
    private String prenom;
}
