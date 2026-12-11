package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.RefreshToken;
import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;
    private final RefreshTokenMapper mapper;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpaRepository, RefreshTokenMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(token)));
    }

    @Override
    public Optional<RefreshToken> findByJti(String jti) {
        return jpaRepository.findByJti(jti).map(mapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByJtiPourMiseAJour(String jti) {
        return jpaRepository.findAndLockByJti(jti).map(mapper::toDomain);
    }

    @Override
    public List<RefreshToken> findActifsParUtilisateur(Long utilisateurId) {
        return jpaRepository.findByUtilisateurIdAndRevoqueLeIsNull(utilisateurId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void revoquerFamille(String familleId, LocalDateTime instant) {
        jpaRepository.revoquerFamille(familleId, instant);
    }

    @Override
    @Transactional
    public void revoquerTous(Long utilisateurId, LocalDateTime instant) {
        jpaRepository.revoquerTous(utilisateurId, instant);
    }

    @Override
    @Transactional
    public void purgerExpires(LocalDateTime limite) {
        jpaRepository.purgerExpires(limite);
    }
}
