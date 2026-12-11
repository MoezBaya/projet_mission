package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.RefreshToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findByJti(String jti);

    /**
     * Comme {@link #findByJti} mais verrouille la ligne jusqu'a la fin de la transaction :
     * deux rafraichissements simultanes du meme jeton sont ainsi serialises, le second
     * voit le jeton deja consomme et declenche la detection de rejeu.
     */
    Optional<RefreshToken> findByJtiPourMiseAJour(String jti);

    List<RefreshToken> findActifsParUtilisateur(Long utilisateurId);

    /** Revoque tous les jetons d'une famille (detection de rejeu). */
    void revoquerFamille(String familleId, LocalDateTime instant);

    /** Revoque tous les jetons d'un compte (deconnexion globale, changement de mot de passe). */
    void revoquerTous(Long utilisateurId, LocalDateTime instant);

    /** Supprime les jetons expires et revoques depuis plus de limite. */
    void purgerExpires(LocalDateTime limite);
}
