package com.example.projet_mission.personnel.infrastructure.web;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PersonnelResponse {
    private Long id;
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String role;
}
