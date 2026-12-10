package com.example.projet_mission.vehicule.infrastructure.persistence;

import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class VehiculeRepositoryAdapter implements VehiculeRepository {

    /** Valeur jamais attribuée par IDENTITY : sert de « aucun id exclu ». */
    private static final long AUCUN_ID = -1L;

    private final VehiculeJpaRepository jpaRepository;
    private final VehiculeMapper mapper;

    public VehiculeRepositoryAdapter(VehiculeJpaRepository jpaRepository, VehiculeMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Vehicule save(Vehicule vehicule) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(vehicule)));
    }

    @Override
    public Optional<Vehicule> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Vehicule> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByImmatriculation(String immatriculation, Long idExclu) {
        return jpaRepository.existsByImmatriculationAndIdNot(immatriculation, idExclu == null ? AUCUN_ID : idExclu);
    }
}
