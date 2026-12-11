package com.example.projet_mission.identity.infrastructure.security;

import com.example.projet_mission.identity.domain.port.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Hachage des mots de passe via le PasswordEncoder configure par Spring
 * (BCrypt, cout reglable, prefixe d'algorithme stocke avec le hash).
 */
@Component
public class SpringPasswordHasher implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;
    private final String hashFactice;

    public SpringPasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        // Calcule une seule fois au demarrage : sert a egaliser le temps de reponse
        // du login pour un email inexistant, sans recalculer a chaque tentative.
        this.hashFactice = passwordEncoder.encode("factice-" + UUID.randomUUID());
    }

    @Override
    public String hash(String motDePasseClair) {
        return passwordEncoder.encode(motDePasseClair);
    }

    @Override
    public boolean matches(String motDePasseClair, String motDePasseHache) {
        if (motDePasseClair == null || motDePasseHache == null || motDePasseHache.isBlank()) {
            return false;
        }
        try {
            return passwordEncoder.matches(motDePasseClair, motDePasseHache);
        } catch (RuntimeException e) {
            // Hash malformate : echec de verification, jamais une erreur 500.
            return false;
        }
    }

    @Override
    public String hashFactice() {
        return hashFactice;
    }

    @Override
    public boolean needsUpgrade(String hash) {
        if (hash == null || hash.isBlank()) {
            return false;
        }
        try {
            // Spring Security 7 : upgradeEncoding renvoie un boolean.
            return passwordEncoder.upgradeEncoding(hash);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
