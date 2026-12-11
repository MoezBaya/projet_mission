package com.example.projet_mission.shared.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Hachage SHA-256 des jetons de rafraichissement.
 *
 * Seul le hash est stocke en base : si la base est volee, les jetons enregistres
 * ne peuvent pas etre rejoues tels quels. SHA-256 suffit ici : le jeton est une
 * valeur aleatoire de forte entropie, pas un mot de passe.
 */
public final class HacheurJeton {

    private HacheurJeton() {
    }

    public static String sha256(String valeur) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(valeur.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte octet : hash) {
                hex.append(String.format("%02x", octet));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible sur cette plateforme", e);
        }
    }
}
