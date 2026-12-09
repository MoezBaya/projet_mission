package com.example.projet_mission.user.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Utilisateur;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UtilisateurRepositoryAdapter implements UtilisateurRepository {

    private final UtilisateurJpaRepository jpaRepository;
    private final UtilisateurMapper mapper;

    public UtilisateurRepositoryAdapter(UtilisateurJpaRepository jpaRepository,
                                        UtilisateurMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Utilisateur save(Utilisateur u) {
        UtilisateurJpaEntity entity = mapper.toJpaEntity(u);
        UtilisateurJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Utilisateur> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);   // ✅ mapper, pas this::toDomain
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);   // ✅
    }

    @Override
    public boolean existsByCin(Integer cin) {
        return jpaRepository.existsByCin(cin);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public void delete(Utilisateur utilisateur) {

    }

    @Override
    public boolean existsByTelephone(String telephone) {
        return jpaRepository.existsByTelephone(telephone);
    }
}