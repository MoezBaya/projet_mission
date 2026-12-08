package com.example.projet_mission.personnel.dto;

import com.example.projet_mission.user.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonnelRequest {
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String motDePasse;
    private Role role;
}
