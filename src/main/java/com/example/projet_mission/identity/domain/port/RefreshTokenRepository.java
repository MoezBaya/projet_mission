package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.RefreshToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findByJti(String jti);

    Optional<RefreshToken> findByJtiPourMiseAJour(String jti);

    List<RefreshToken> findActifsParUtilisateur(Long utilisateurId);

    void revoquerFamille(String familleId, LocalDateTime instant);

    void revoquerTous(Long utilisateurId, LocalDateTime instant);

    void purgerExpires(LocalDateTime limite);
}
