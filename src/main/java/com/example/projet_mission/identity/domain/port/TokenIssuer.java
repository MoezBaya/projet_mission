package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.JetonEmis;
import com.example.projet_mission.identity.domain.model.Utilisateur;

/**
 * Emission des jetons, implementee cote infrastructure (JWT).
 * Le domaine ne connait ni le format du jeton, ni sa duree de vie.
 */
public interface TokenIssuer {

    /** Jeton d'acces : court, utilise sur chaque appel d'API. */
    JetonEmis emettreAccessToken(Utilisateur utilisateur);

    /** Jeton de rafraichissement : long, rotatif, revoable cote serveur. */
    JetonEmis emettreRefreshToken(Utilisateur utilisateur);
}
