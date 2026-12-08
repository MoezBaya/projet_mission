package com.example.projet_mission.personnel.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonnelJpaRepository extends JpaRepository<PersonnelJpaEntity, Long> {
    boolean existsByCin(Integer cin);
    boolean existsByEmail(String email);
}
