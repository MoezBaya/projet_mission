package com.example.projet_mission.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UtilisateurProfileResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Object role;
}

