package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import org.springframework.stereotype.Component;

@Component
public class TentativeConnexionMapper {

    public TentativeConnexionJpaEntity toEntity(TentativeConnexion t) {
        TentativeConnexionJpaEntity e = new TentativeConnexionJpaEntity();
        e.setId(t.getId());
        e.setPortee(t.getPortee());
        e.setCle(t.getCle());
        e.setAdresseIp(t.getAdresseIp());
        e.setNombreEchecs(t.getNombreEchecs());
        e.setDerniereTentativeLe(t.getDerniereTentativeLe());
        e.setVerrouilleJusqua(t.getVerrouilleJusqua());
        return e;
    }

    public TentativeConnexion toDomain(TentativeConnexionJpaEntity e) {
        TentativeConnexion t = TentativeConnexion.creer(e.getPortee(), e.getCle(), e.getAdresseIp());
        t.setId(e.getId());
        t.setNombreEchecs(e.getNombreEchecs());
        t.setDerniereTentativeLe(e.getDerniereTentativeLe());
        t.setVerrouilleJusqua(e.getVerrouilleJusqua());
        return t;
    }
}
