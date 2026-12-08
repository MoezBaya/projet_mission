package com.example.projet_mission.personnel.infrastructure.web;

import com.example.projet_mission.user.domain.model.Role;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PersonnelRequest {
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String motDePasse;
    private Role role;
}
