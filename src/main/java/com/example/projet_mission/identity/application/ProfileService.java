package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.ModifierProfileCommand;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consultation et modification du profil de l'utilisateur connecté. */
@Service
public class ProfileService {

    private final UtilisateurService utilisateurService;

    public ProfileService(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Transactional(readOnly = true)
    public Utilisateur voir(String email) {
        return utilisateurService.trouverParEmail(email);
    }

    @Transactional
    public Utilisateur modifier(String email, ModifierProfileCommand cmd) {
        Utilisateur utilisateur = utilisateurService.trouverParEmail(email);
        return utilisateurService.modifierProfil(utilisateur.getId(), cmd);
    }
}
