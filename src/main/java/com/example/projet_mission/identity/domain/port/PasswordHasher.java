package com.example.projet_mission.identity.domain.port;

/** Hachage des mots de passe, implémenté côté infrastructure. */
public interface PasswordHasher {

    String hash(String motDePasseClair);

    boolean matches(String motDePasseClair, String motDePasseHache);
}
