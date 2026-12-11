package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TentativeConnexionRepository {

    Optional<TentativeConnexion> findByPorteeEtCle(PorteeTentative portee, String cle);

    Optional<TentativeConnexion> findByPorteeEtClePourMiseAJour(PorteeTentative portee, String cle);

    TentativeConnexion save(TentativeConnexion tentative);

    void purgerExpires(LocalDateTime limite);
}
