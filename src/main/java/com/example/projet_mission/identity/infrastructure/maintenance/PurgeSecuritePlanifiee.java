package com.example.projet_mission.identity.infrastructure.maintenance;

import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Nettoyage periodique des tables de securite. Sans cette tache, les refresh tokens
 * expires et les compteurs de verrouillage echus s'accumuleraient indefiniment.
 *
 * Par defaut tous les jours a 03h00 ; la frequence se regle avec
 * {@code app.maintenance.purge-cron}.
 */
@Component
public class PurgeSecuritePlanifiee {

    private static final Logger log = LoggerFactory.getLogger(PurgeSecuritePlanifiee.class);

    private final RefreshTokenRepository refreshTokens;
    private final TentativeConnexionRepository tentatives;
    private final Clock clock;

    public PurgeSecuritePlanifiee(RefreshTokenRepository refreshTokens,
                                  TentativeConnexionRepository tentatives,
                                  Clock clock) {
        this.refreshTokens = refreshTokens;
        this.tentatives = tentatives;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.maintenance.purge-cron:0 0 3 * * *}")
    public void purger() {
        LocalDateTime maintenant = LocalDateTime.now(clock);
        refreshTokens.purgerExpires(maintenant);
        tentatives.purgerExpires(maintenant);
        log.info("Purge de securite executee");
    }
}
