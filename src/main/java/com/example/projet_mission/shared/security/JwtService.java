package com.example.projet_mission.shared.security;

import com.example.projet_mission.shared.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/**
 * Emission et verification des jetons JWT (HS256).
 *
 * - signature verifiee, emetteur impose, expiration verifiee ;
 * - claim "typ" qui distingue access / refresh : un jeton de rafraichissement
 *   ne peut pas etre utilise comme jeton d'acces ;
 * - claim "jti" (identifiant unique) pour la rotation et la revocation ;
 * - aucune information sensible dans le payload.
 */
@Service
public class JwtService {

    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TYPE = "typ";

    private final SecretKey signingKey;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        byte[] octets;
        try {
            octets = Decoders.BASE64.decode(properties.secret());
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "app.jwt.secret doit etre une cle Base64 valide (openssl rand -base64 32)", e);
        }
        if (octets.length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret doit faire au moins 32 octets (256 bits) pour l'algorithme HS256");
        }
        this.signingKey = Keys.hmacShaKeyFor(octets);
        this.properties = properties;
    }

    public String genererAccessToken(String sujet, String role, String jti) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(sujet)
                .id(jti)
                .issuer(properties.issuer())
                .claim(CLAIM_ROLE, role)
                .claim(CLAIM_TYPE, TokenType.ACCESS.name())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(properties.accessTokenTtl())))
                .signWith(signingKey)
                .compact();
    }

    public String genererRefreshToken(String sujet, String jti) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(sujet)
                .id(jti)
                .issuer(properties.issuer())
                .claim(CLAIM_TYPE, TokenType.REFRESH.name())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(properties.refreshTokenTtl())))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Verifie signature, emetteur, expiration et type attendu. Retourne vide si le
     * jeton est invalide : aucun detail n'est renvoye a l'appelant.
     */
    public Optional<Claims> parse(String token, TokenType typeAttendu) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(properties.issuer())
                    .clockSkewSeconds(properties.skewEffectif().toSeconds())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String type = claims.get(CLAIM_TYPE, String.class);
            if (!typeAttendu.name().equals(type)) {
                return Optional.empty();
            }
            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Sujet (email) porte par un jeton d'acces valide, ou vide. */
    public Optional<String> extraireSujetSiValide(String token) {
        return parse(token, TokenType.ACCESS).map(Claims::getSubject);
    }

    /** Identifiant unique de jeton, utilise pour la rotation et la revocation. */
    public String nouveauJti() {
        return UUID.randomUUID().toString();
    }
}
