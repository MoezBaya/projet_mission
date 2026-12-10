package com.example.projet_mission.identity.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenJpaEntity, Long> {

    Optional<RefreshTokenJpaEntity> findByJti(String jti);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from RefreshTokenJpaEntity t where t.jti = :jti")
    Optional<RefreshTokenJpaEntity> findAndLockByJti(@Param("jti") String jti);

    List<RefreshTokenJpaEntity> findByUtilisateurIdAndRevoqueLeIsNull(Long utilisateurId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RefreshTokenJpaEntity t set t.revoqueLe = :instant "
            + "where t.familleId = :familleId and t.revoqueLe is null")
    void revoquerFamille(@Param("familleId") String familleId, @Param("instant") LocalDateTime instant);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RefreshTokenJpaEntity t set t.revoqueLe = :instant "
            + "where t.utilisateurId = :utilisateurId and t.revoqueLe is null")
    void revoquerTous(@Param("utilisateurId") Long utilisateurId, @Param("instant") LocalDateTime instant);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from RefreshTokenJpaEntity t where t.expireLe < :limite")
    void purgerExpires(@Param("limite") LocalDateTime limite);
}
