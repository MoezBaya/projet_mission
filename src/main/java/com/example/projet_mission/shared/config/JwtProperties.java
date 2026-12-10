package com.example.projet_mission.shared.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuration JWT. Aucun secret n'est stocke en dur : la cle provient de la variable
 * d'environnement JWT_SECRET et l'application refuse de demarrer si elle est absente
 * ou trop courte (echec au demarrage plutot qu'en production).
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank(message = "JWT_SECRET est obligatoire (openssl rand -base64 32)") String secret,
        @NotBlank(message = "app.jwt.issuer est obligatoire") String issuer,
        @NotNull(message = "app.jwt.access-token-ttl est obligatoire") Duration accessTokenTtl,
        @NotNull(message = "app.jwt.refresh-token-ttl est obligatoire") Duration refreshTokenTtl,
        Duration clockSkew) {

    private static final Duration DUREE_ACCESS_MAX = Duration.ofHours(1);
    private static final Duration DUREE_REFRESH_MAX = Duration.ofDays(30);

    public JwtProperties {
        if (accessTokenTtl != null) {
            if (accessTokenTtl.isNegative() || accessTokenTtl.isZero()) {
                throw new IllegalArgumentException("app.jwt.access-token-ttl doit etre strictement positif");
            }
            if (accessTokenTtl.compareTo(DUREE_ACCESS_MAX) > 0) {
                throw new IllegalArgumentException("app.jwt.access-token-ttl ne doit pas depasser 1 heure");
            }
        }
        if (refreshTokenTtl != null) {
            if (refreshTokenTtl.isNegative() || refreshTokenTtl.isZero()) {
                throw new IllegalArgumentException("app.jwt.refresh-token-ttl doit etre strictement positif");
            }
            if (refreshTokenTtl.compareTo(DUREE_REFRESH_MAX) > 0) {
                throw new IllegalArgumentException("app.jwt.refresh-token-ttl ne doit pas depasser 30 jours");
            }
        }
    }

    /** Tolerance d'horloge appliquee a la verification des dates du jeton. */
    public Duration skewEffectif() {
        return clockSkew == null ? Duration.ofSeconds(30) : clockSkew;
    }
}
