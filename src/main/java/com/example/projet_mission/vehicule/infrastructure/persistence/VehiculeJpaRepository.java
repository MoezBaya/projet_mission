package com.example.projet_mission.vehicule.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculeJpaRepository extends JpaRepository<VehiculeJpaEntity, Long> {

    boolean existsByImmatriculationAndIdNot(String immatriculation, Long id);
}
