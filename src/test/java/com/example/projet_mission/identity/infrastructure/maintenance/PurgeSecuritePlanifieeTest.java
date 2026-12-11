package com.example.projet_mission.identity.infrastructure.maintenance;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.RefreshToken;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PurgeSecuritePlanifieeTest {

    private static final ZoneId ZONE = ZoneId.of("UTC");
    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 10, 3, 0);

    @Test
    @DisplayName("la purge est lancee sur les deux tables avec l'heure courante")
    void purgeLesDeuxTables() {
        LocalDateTime[] limites = new LocalDateTime[2];

        RefreshTokenRepository jetons = new RefreshTokenRepository() {
            public RefreshToken save(RefreshToken token) { return token; }
            public Optional<RefreshToken> findByJti(String jti) { return Optional.empty(); }
            public Optional<RefreshToken> findByJtiPourMiseAJour(String jti) { return Optional.empty(); }
            public List<RefreshToken> findActifsParUtilisateur(Long utilisateurId) { return List.of(); }
            public void revoquerFamille(String familleId, LocalDateTime instant) { }
            public void revoquerTous(Long utilisateurId, LocalDateTime instant) { }
            public void purgerExpires(LocalDateTime limite) { limites[0] = limite; }
        };
        TentativeConnexionRepository tentatives = new TentativeConnexionRepository() {
            public Optional<TentativeConnexion> findByPorteeEtCle(PorteeTentative portee, String cle) { return Optional.empty(); }
            public Optional<TentativeConnexion> findByPorteeEtClePourMiseAJour(PorteeTentative portee, String cle) { return Optional.empty(); }
            public TentativeConnexion save(TentativeConnexion tentative) { return tentative; }
            public void purgerExpires(LocalDateTime limite) { limites[1] = limite; }
        };

        Clock horloge = Clock.fixed(MAINTENANT.atZone(ZONE).toInstant(), ZONE);
        new PurgeSecuritePlanifiee(jetons, tentatives, horloge).purger();

        assertEquals(MAINTENANT, limites[0]);
        assertEquals(MAINTENANT, limites[1]);
    }
}
