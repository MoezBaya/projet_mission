package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurJpaRepository extends JpaRepository<UtilisateurJpaEntity, Long> {

    Optional<UtilisateurJpaEntity> findByEmail(String email);

    List<UtilisateurJpaEntity> findAllByRoleNot(Role role);

    boolean existsByRole(Role role);

    boolean existsByCinAndIdNot(String cin, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByTelephoneAndIdNot(String telephone, Long id);
}
