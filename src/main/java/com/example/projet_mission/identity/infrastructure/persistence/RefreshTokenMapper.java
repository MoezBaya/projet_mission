package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.RefreshToken;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenMapper {

    public RefreshTokenJpaEntity toEntity(RefreshToken t) {
        RefreshTokenJpaEntity e = new RefreshTokenJpaEntity();
        e.setId(t.getId());
        e.setUtilisateurId(t.getUtilisateurId());
        e.setJti(t.getJti());
        e.setHashJeton(t.getHashJeton());
        e.setFamilleId(t.getFamilleId());
        e.setExpireLe(t.getExpireLe());
        e.setRevoqueLe(t.getRevoqueLe());
        e.setRemplaceParJti(t.getRemplaceParJti());
        e.setUtilise(t.isUtilise());
        return e;
    }

    public RefreshToken toDomain(RefreshTokenJpaEntity e) {
        RefreshToken t = new RefreshToken();
        t.setId(e.getId());
        t.setUtilisateurId(e.getUtilisateurId());
        t.setJti(e.getJti());
        t.setHashJeton(e.getHashJeton());
        t.setFamilleId(e.getFamilleId());
        t.setExpireLe(e.getExpireLe());
        t.setRevoqueLe(e.getRevoqueLe());
        t.setRemplaceParJti(e.getRemplaceParJti());
        t.setUtilise(e.isUtilise());
        return t;
    }
}
