package com.example.projet_mission.identity.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Jeton de rafraichissement, conserve cote serveur.
 *
 * Seul le SHA-256 du jeton est stocke : si la base est volee, les jetons
 * enregistres ne peuvent pas etre rejoues tels quels.
 *
 * Rotation : chaque rafraichissement marque le jeton consomme comme utilise et en
 * cree un nouveau de la meme famille. Si un jeton deja consomme est rejoue, c'est
 * un vol : toute la famille est revoquee.
 */
@Getter
@Setter
public class RefreshToken {

    private Long id;
    private Long utilisateurId;
    private String jti;
    private String hashJeton;
    private String familleId;
    private LocalDateTime expireLe;
    private LocalDateTime revoqueLe;
    private String remplaceParJti;
    private boolean utilise;

    public static RefreshToken creer(Long utilisateurId, String jti, String hashJeton,
                                     String familleId, LocalDateTime expireLe) {
        RefreshToken token = new RefreshToken();
        token.utilisateurId = utilisateurId;
        token.jti = jti;
        token.hashJeton = hashJeton;
        token.familleId = familleId;
        token.expireLe = expireLe;
        return token;
    }

    public boolean estExpire(LocalDateTime maintenant) {
        return expireLe != null && expireLe.isBefore(maintenant);
    }

    public boolean estRevoque() {
        return revoqueLe != null;
    }

    /** Un jeton deja consomme qui revient : tentative de rejeu. */
    public boolean estRejoue() {
        return utilise;
    }

    public void marquerUtilise(String nouveauJti, LocalDateTime instant) {
        this.utilise = true;
        this.remplaceParJti = nouveauJti;
        this.revoqueLe = instant;
    }

    public void revoquer(LocalDateTime instant) {
        this.revoqueLe = instant;
    }
}
