package com.example.projet_mission.vehicule.domain.port;

import com.example.projet_mission.vehicule.domain.model.Vehicule;

import java.util.List;
import java.util.Optional;

public interface VehiculeRepository {

    Vehicule save(Vehicule vehicule);

    Optional<Vehicule> findById(Long id);

    List<Vehicule> findAll();

    void deleteById(Long id);

    /** {@code idExclu} peut être null (création) ou l'id du véhicule modifié. */
    boolean existsByImmatriculation(String immatriculation, Long idExclu);
}
