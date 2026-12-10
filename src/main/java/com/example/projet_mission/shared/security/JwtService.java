package com.example.projet_mission.shared.security;

import com.example.projet_mission.shared.config.JwtProperties;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Optional;

/** Émission et validation des tokens JWT (HS256). Ne connaît aucun concept métier. */
@Service
public class JwtService {

    private static final String CLAIM_ROLE = "role";

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(JwtProperties properties) {
        // Échoue au démarrage si la clé est trop courte (< 256 bits).
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.expirationMs = properties.expirationMs();
    }

    public String generer(String sujet, String role) {
        long maintenant = System.currentTimeMillis();
        return Jwts.builder()
                .subject(sujet)
                .claim(CLAIM_ROLE, role)
                .issuedAt(new Date(maintenant))
                .expiration(new Date(maintenant + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    /** Retourne le sujet du token s'il est authentique et non expiré, sinon vide. */
    public Optional<String> extraireSujetSiValide(String token) {
        try {
            String sujet = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.ofNullable(sujet);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
