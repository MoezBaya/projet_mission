package com.example.projet_mission.chauffeur.infrastructure.persistence;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ChauffeurRepositoryAdapter implements ChauffeurRepository {

    /** Valeur jamais attribuée par IDENTITY : sert de « aucun id exclu ». */
    private static final long AUCUN_ID = -1L;

    private final ChauffeurJpaRepository jpaRepository;
    private final ChauffeurMapper mapper;

    public ChauffeurRepositoryAdapter(ChauffeurJpaRepository jpaRepository, ChauffeurMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Chauffeur save(Chauffeur chauffeur) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(chauffeur)));
    }

    @Override
    public Optional<Chauffeur> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Chauffeur> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByNumeroPermis(String numeroPermis, Long idExclu) {
        return jpaRepository.existsByNumeroPermisAndIdNot(numeroPermis, idExclu == null ? AUCUN_ID : idExclu);
    }
}
