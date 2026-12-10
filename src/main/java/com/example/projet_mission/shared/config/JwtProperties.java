package com.example.projet_mission.shared.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param secret       clé HMAC encodée en Base64 (32 octets minimum), ex. : {@code openssl rand -base64 32}
 * @param expirationMs durée de validité du token en millisecondes
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(@NotBlank String secret, @Positive long expirationMs) {
}
