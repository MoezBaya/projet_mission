package com.example.projet_mission.user.application;

import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.shared.validator.UtilisateurValidator;
import com.example.projet_mission.user.domain.model.Utilisateur;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import com.example.projet_mission.user.infrastructure.web.dto.UtilisateurProfileResponse;
import com.example.projet_mission.user.infrastructure.web.dto.UtilisateurRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurValidator validator;

    public ProfileService(UtilisateurRepository utilisateurRepository,
                          UtilisateurValidator validator) {
        this.utilisateurRepository = utilisateurRepository;
        this.validator = validator;
    }

    // ============================================================
    // 1. VOIR PROFILE
    // ============================================================
    @Transactional(readOnly = true)
    public UtilisateurProfileResponse voirProfile(String email) {
        Utilisateur utilisateur = chargerParEmail(email);
        return toProfileResponse(utilisateur);
    }

    // ============================================================
    // 2. MODIFIER PROFILE
    // ============================================================
    @Transactional
    public UtilisateurProfileResponse modifierProfile(String email, UtilisateurRequest request) {
        Utilisateur utilisateur = chargerParEmail(email);

        // Validation des champs
        validator.validerChampsModification(request.getNom(), request.getPrenom());

        // Mise à jour
        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());
      /*  if (request.getTelephone() != null && !request.getTelephone().isBlank()) {
            utilisateur.setTelephone(request.getTelephone());
        }*/

        Utilisateur saved = utilisateurRepository.save(utilisateur);
        return toProfileResponse(saved);
    }

    // ============================================================
    // HELPERS
    // ============================================================
    private Utilisateur chargerParEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));
    }

    private UtilisateurProfileResponse toProfileResponse(Utilisateur u) {
        return new UtilisateurProfileResponse(
                u.getId(),
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getTelephone(),
                u.getRole().name()
        );
    }
}
