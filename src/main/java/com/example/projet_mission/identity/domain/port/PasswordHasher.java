package com.example.projet_mission.identity.domain.port;

/**
 * Hachage des mots de passe, implemente cote infrastructure.
 */
public interface PasswordHasher {

    String hash(String motDePasseClair);

    boolean matches(String motDePasseClair, String motDePasseHache);

    /**
     * Hash d'un mot de passe quelconque, calcule une seule fois au demarrage.
     * Sert a egaliser le temps de reponse du login : sans cela, un email
     * inexistant repond plus vite qu'un email valide, ce qui permet d'enumerer
     * les comptes enregistres.
     */
    String hashFactice();

    /**
     * Vrai si le hash existant doit etre remplace (changement d'algorithme ou de
     * cout de hachage). Le rehachage se fait au prochain login reussi.
     */
    boolean needsUpgrade(String hash);
}
