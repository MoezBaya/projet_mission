package com.example.projet_mission.chauffeur.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChauffeurJpaRepository extends JpaRepository<ChauffeurJpaEntity, Long> {

    boolean existsByNumeroPermisAndIdNot(String numeroPermis, Long id);
}
