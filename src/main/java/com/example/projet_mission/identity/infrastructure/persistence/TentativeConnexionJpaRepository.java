package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TentativeConnexionJpaRepository extends JpaRepository<TentativeConnexionJpaEntity, Long> {

    Optional<TentativeConnexionJpaEntity> findByPorteeAndCle(PorteeTentative portee, String cle);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TentativeConnexionJpaEntity t where t.portee = :portee and t.cle = :cle")
    Optional<TentativeConnexionJpaEntity> findAndLockByPorteeAndCle(@Param("portee") PorteeTentative portee,
                                                                    @Param("cle") String cle);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from TentativeConnexionJpaEntity t where t.verrouilleJusqua is not null and t.verrouilleJusqua < :limite")
    void purgerExpires(@Param("limite") LocalDateTime limite);
}
