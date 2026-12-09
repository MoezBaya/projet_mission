package com.example.projet_mission.user.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilisateurJpaRepository extends JpaRepository<UtilisateurJpaEntity, Long> {
    Optional<UtilisateurJpaEntity> findByEmail(String email);
    boolean existsByCin(Integer cin);
    boolean existsByEmail(String email);
    boolean existsByTelephone(String telephone);
}
