package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository {

    Utilisateur save(Utilisateur utilisateur, String hashMotDePasse);

    Optional<Utilisateur> findById(Long id);

    Optional<Utilisateur> findByEmail(String email);

    Optional<IdentifiantsCompte> findIdentifiantsParEmail(String email);

    List<Utilisateur> findAllByIds(Collection<Long> ids);

    List<Utilisateur> findAllByRoleNot(Role role);

    boolean existsByRole(Role role);

    void deleteById(Long id);


    boolean existsByCin(String cin, Long idExclu);

    boolean existsByEmail(String email, Long idExclu);

    boolean existsByTelephone(String telephone, Long idExclu);
}
