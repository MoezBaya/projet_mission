package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TentativeConnexionRepository {

    Optional<TentativeConnexion> findByPorteeEtCle(PorteeTentative portee, String cle);

    /**
     * Comme {@link #findByPorteeEtCle} mais verrouille la ligne jusqu'a la fin de la
     * transaction : des echecs simultanes ne s'ecrasent plus et le compteur est exact.
     */
    Optional<TentativeConnexion> findByPorteeEtClePourMiseAJour(PorteeTentative portee, String cle);

    TentativeConnexion save(TentativeConnexion tentative);

    /** Supprime les compteurs dont le verrouillage est expire. */
    void purgerExpires(LocalDateTime limite);
}
