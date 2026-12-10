package com.example.projet_mission.chauffeur.domain.port;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;

import java.util.List;
import java.util.Optional;

public interface ChauffeurRepository {

    Chauffeur save(Chauffeur chauffeur);

    Optional<Chauffeur> findById(Long id);

    List<Chauffeur> findAll();

    void deleteById(Long id);

    /** {@code idExclu} peut être null (création) ou l'id du chauffeur modifié. */
    boolean existsByNumeroPermis(String numeroPermis, Long idExclu);
}
