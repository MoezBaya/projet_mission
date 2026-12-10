package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.CreerUtilisateurCommand;
import com.example.projet_mission.identity.application.command.ModifierUtilisateurCommand;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestion du personnel administratif (directeur, directeur logistique, chef de parc).
 * Les chauffeurs ne passent jamais par ici : voir {@code ChauffeurService}.
 */
@Service
public class PersonnelService {

    private final UtilisateurService utilisateurService;

    public PersonnelService(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Transactional
    public Utilisateur creer(CreerUtilisateurCommand cmd) {
        verifierRolePersonnel(cmd.role());
        return utilisateurService.creer(cmd);
    }

    @Transactional
    public Utilisateur modifier(Long id, ModifierUtilisateurCommand cmd, String emailActeur) {
        Utilisateur existant = trouver(id);
        Role nouveauRole = cmd.role() != null ? cmd.role() : existant.getRole();
        verifierRolePersonnel(nouveauRole);

        if (estActeur(existant, emailActeur) && nouveauRole != existant.getRole()) {
            throw new BusinessException("Vous ne pouvez pas modifier votre propre rôle");
        }
        return utilisateurService.modifier(id, cmd);
    }

    @Transactional
    public void supprimer(Long id, String emailActeur) {
        Utilisateur existant = trouver(id);
        if (estActeur(existant, emailActeur)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte");
        }
        utilisateurService.supprimer(id);
    }

    @Transactional(readOnly = true)
    public Utilisateur trouver(Long id) {
        Utilisateur utilisateur = utilisateurService.trouver(id);
        if (!utilisateur.getRole().estPersonnel()) {
            throw new NotFoundException("Personnel introuvable : " + id);
        }
        return utilisateur;
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> lister() {
        return utilisateurService.listerPersonnel();
    }

    private static void verifierRolePersonnel(Role role) {
        if (role == null || !role.estPersonnel()) {
            throw new BusinessException("Rôle invalide pour un membre du personnel : " + role);
        }
    }

    private static boolean estActeur(Utilisateur utilisateur, String emailActeur) {
        return utilisateur.getEmail().equalsIgnoreCase(emailActeur);
    }
}
