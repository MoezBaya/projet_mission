package com.example.projet_mission.shared.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Regles de durcissement : politique de mot de passe, verrouillage de compte,
 * limitation des tentatives de connexion et cout du hachage.
 */
@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        @NotNull(message = "app.security.max-failed-attempts est obligatoire")
        @Min(1) @Max(100) Integer maxFailedAttempts,
        @NotNull(message = "app.security.lockout-duration est obligatoire")
        Duration lockoutDuration,
        @NotNull(message = "app.security.max-failed-attempts-per-ip est obligatoire")
        @Min(1) @Max(1000) Integer maxFailedAttemptsPerIp,
        @NotNull(message = "app.security.ip-lockout-duration est obligatoire")
        Duration ipLockoutDuration,
        @NotNull(message = "app.security.password-min-length est obligatoire")
        @Min(8) @Max(128) Integer passwordMinLength,
        @NotNull(message = "app.security.bcrypt-strength est obligatoire")
        @Min(4) @Max(31) Integer bcryptStrength) {

    public SecurityProperties {
        if (lockoutDuration != null && (lockoutDuration.isNegative() || lockoutDuration.isZero())) {
            throw new IllegalArgumentException("app.security.lockout-duration doit etre strictement positif");
        }
        if (ipLockoutDuration != null && (ipLockoutDuration.isNegative() || ipLockoutDuration.isZero())) {
            throw new IllegalArgumentException("app.security.ip-lockout-duration doit etre strictement positif");
        }
    }
}
