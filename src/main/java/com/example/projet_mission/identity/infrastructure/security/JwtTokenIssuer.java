package com.example.projet_mission.identity.infrastructure.security;

import com.example.projet_mission.identity.domain.model.JetonEmis;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.TokenIssuer;
import com.example.projet_mission.shared.config.JwtProperties;
import com.example.projet_mission.shared.security.JwtService;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JwtTokenIssuer implements TokenIssuer {

    private final JwtService jwtService;
    private final JwtProperties properties;

    public JwtTokenIssuer(JwtService jwtService, JwtProperties properties) {
        this.jwtService = jwtService;
        this.properties = properties;
    }

    @Override
    public JetonEmis emettreAccessToken(Utilisateur utilisateur) {
        String jti = jwtService.nouveauJti();
        String jeton = jwtService.genererAccessToken(utilisateur.getEmail(), utilisateur.getRole().name(), jti);
        return new JetonEmis(jeton, jti, Instant.now().plus(properties.accessTokenTtl()));
    }

    @Override
    public JetonEmis emettreRefreshToken(Utilisateur utilisateur) {
        String jti = jwtService.nouveauJti();
        String jeton = jwtService.genererRefreshToken(utilisateur.getEmail(), jti);
        return new JetonEmis(jeton, jti, Instant.now().plus(properties.refreshTokenTtl()));
    }
}
