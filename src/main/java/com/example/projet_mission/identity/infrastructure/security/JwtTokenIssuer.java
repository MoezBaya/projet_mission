package com.example.projet_mission.identity.infrastructure.security;

import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.TokenIssuer;
import com.example.projet_mission.shared.security.JwtService;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenIssuer implements TokenIssuer {

    private final JwtService jwtService;

    public JwtTokenIssuer(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public String emettre(Utilisateur utilisateur) {
        return jwtService.generer(utilisateur.getEmail(), utilisateur.getRole().name());
    }
}
