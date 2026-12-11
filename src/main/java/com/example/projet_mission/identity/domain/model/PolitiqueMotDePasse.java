package com.example.projet_mission.identity.domain.model;

import com.example.projet_mission.shared.domain.exception.BusinessException;

import java.util.List;
import java.util.Locale;

/**
 * Regles de robustesse d'un mot de passe. Domaine pur : aucune dependance Spring.
 *
 * La longueur maximale de 72 caracteres est imposee par BCrypt : au-dela, seuls
 * les 72 premiers caracteres sont pris en compte, ce qui reduit l'entropie
 * reellement utilisee.
 */
public final class PolitiqueMotDePasse {

    public static final int LONGUEUR_MAX = 72;

    private static final List<String> MOTS_DE_PASSE_COURANTS = List.of(
            "password", "motdepasse", "azertyuiop", "qwertyuiop", "12345678", "123456789",
            "administrateur", "adminadmin", "welcome1", "mission2024", "projetmission");

    private PolitiqueMotDePasse() {
    }

    public static void valider(String motDePasse, int longueurMin, String email, String nom, String prenom) {
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new BusinessException("Le mot de passe est obligatoire");
        }
        if (motDePasse.length() < longueurMin) {
            throw new BusinessException("Le mot de passe doit contenir au moins " + longueurMin + " caracteres");
        }
        if (motDePasse.length() > LONGUEUR_MAX) {
            throw new BusinessException("Le mot de passe ne peut pas depasser " + LONGUEUR_MAX + " caracteres");
        }
        if (motDePasse.chars().anyMatch(Character::isWhitespace)) {
            throw new BusinessException("Le mot de passe ne doit pas contenir d'espace");
        }

        boolean majuscule = motDePasse.chars().anyMatch(Character::isUpperCase);
        boolean minuscule = motDePasse.chars().anyMatch(Character::isLowerCase);
        boolean chiffre = motDePasse.chars().anyMatch(Character::isDigit);
        boolean special = motDePasse.chars().anyMatch(c -> !Character.isLetterOrDigit(c));

        if (!majuscule || !minuscule || !chiffre || !special) {
            throw new BusinessException(
                    "Le mot de passe doit contenir une minuscule, une majuscule, un chiffre et un caractere special");
        }

        String normalise = motDePasse.toLowerCase(Locale.ROOT);
        for (String courant : MOTS_DE_PASSE_COURANTS) {
            if (normalise.contains(courant)) {
                throw new BusinessException("Ce mot de passe est trop courant, choisissez-en un autre");
            }
        }

        if (email != null && !email.isBlank()) {
            String local = email.split("@")[0].toLowerCase(Locale.ROOT);
            if (local.length() >= 3 && normalise.contains(local)) {
                throw new BusinessException("Le mot de passe ne doit pas contenir votre adresse email");
            }
        }
        if (contientNom(nom, prenom, normalise)) {
            throw new BusinessException("Le mot de passe ne doit pas contenir votre nom");
        }
    }

    private static boolean contientNom(String nom, String prenom, String motDePasseNormalise) {
        if (nom != null && nom.length() >= 3 && motDePasseNormalise.contains(nom.toLowerCase(Locale.ROOT))) {
            return true;
        }
        return prenom != null && prenom.length() >= 3
                && motDePasseNormalise.contains(prenom.toLowerCase(Locale.ROOT));
    }
}
