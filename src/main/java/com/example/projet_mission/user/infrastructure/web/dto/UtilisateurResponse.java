package com.example.projet_mission.user.infrastructure.web.dto;

import com.example.projet_mission.user.domain.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UtilisateurResponse {
    private String token ;
    private Long id ;
    private String nom;
    private String prenom;
    private String email;

    private Role role;
}
