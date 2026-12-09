package com.example.projet_mission.user.domain.port;

import com.example.projet_mission.user.domain.model.Utilisateur;
import java.util.Optional;

public interface UtilisateurRepository {
    Utilisateur save(Utilisateur utilisateur);
    Optional<Utilisateur> findById(Long id);
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByCin(Integer cin);
    boolean existsByEmail(String email);
    void delete(Utilisateur utilisateur);
    boolean existsByTelephone(String telephone);
}
