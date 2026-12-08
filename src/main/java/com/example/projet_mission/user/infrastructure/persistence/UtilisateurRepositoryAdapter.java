package com.example.projet_mission.user.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Utilisateur;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UtilisateurRepositoryAdapter implements UtilisateurRepository {

    private final UtilisateurJpaRepository jpaRepository;

    public UtilisateurRepositoryAdapter(UtilisateurJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Utilisateur save(Utilisateur u) {
        UtilisateurJpaEntity e = jpaRepository.save(toJpaEntity(u));
        return toDomain(e);
    }

    @Override
    public Optional<Utilisateur> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByCin(Integer cin) { return jpaRepository.existsByCin(cin); }

    @Override
    public boolean existsByEmail(String email) { return jpaRepository.existsByEmail(email); }

    @Override
    public void delete(Utilisateur u) {
        jpaRepository.delete(toJpaEntity(u));
    }

    // Mapper simple (للـ Utilisateur الأساسي فقط)
    private UtilisateurJpaEntity toJpaEntity(Utilisateur u) {
        // ما نقدروش ننشئو abstract، لازم subclass-specific
        throw new UnsupportedOperationException("Utiliser PersonnelMapper ou ChauffeurMapper");
    }

    private Utilisateur toDomain(UtilisateurJpaEntity e) {
        throw new UnsupportedOperationException("Utiliser PersonnelMapper ou ChauffeurMapper");
    }
}
