package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class TentativeConnexionRepositoryAdapter implements TentativeConnexionRepository {

    private final TentativeConnexionJpaRepository jpaRepository;
    private final TentativeConnexionMapper mapper;

    public TentativeConnexionRepositoryAdapter(TentativeConnexionJpaRepository jpaRepository,
                                               TentativeConnexionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<TentativeConnexion> findByPorteeEtCle(PorteeTentative portee, String cle) {
        return jpaRepository.findByPorteeAndCle(portee, cle).map(mapper::toDomain);
    }

    @Override
    public Optional<TentativeConnexion> findByPorteeEtClePourMiseAJour(PorteeTentative portee, String cle) {
        return jpaRepository.findAndLockByPorteeAndCle(portee, cle).map(mapper::toDomain);
    }

    @Override
    public TentativeConnexion save(TentativeConnexion tentative) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(tentative)));
    }

    @Override
    @Transactional
    public void purgerExpires(LocalDateTime limite) {
        jpaRepository.purgerExpires(limite);
    }
}
