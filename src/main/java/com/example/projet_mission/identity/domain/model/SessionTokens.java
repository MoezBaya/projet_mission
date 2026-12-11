package com.example.projet_mission.identity.domain.model;

import java.time.Clock;
import java.time.Instant;

/**
 * Jetons d'une session authentifiee.
 *
 * - access token : court (15 minutes par defaut), utilise sur chaque appel ;
 * - refresh token : long, rotatif, revoable cote serveur.
 */
public record SessionTokens(String accessToken,
                            String refreshToken,
                            String tokenType,
                            long expiresIn,
                            long refreshExpiresIn) {

    public static SessionTokens of(String accessToken, String refreshToken,
                                   Instant accessExpireLe, Instant refreshExpireLe, Clock clock) {
        long expiresIn = Math.max(0, accessExpireLe.getEpochSecond() - clock.instant().getEpochSecond());
        long refreshExpiresIn = Math.max(0, refreshExpireLe.getEpochSecond() - clock.instant().getEpochSecond());
        return new SessionTokens(accessToken, refreshToken, "Bearer", expiresIn, refreshExpiresIn);
    }
}
