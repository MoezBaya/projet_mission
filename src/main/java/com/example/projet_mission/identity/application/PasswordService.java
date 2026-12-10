package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.ChangePasswordCommand;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class PasswordService {

    private final UtilisateurRepository repository;
    private final PasswordHasher passwordHasher;

    public PasswordService(UtilisateurRepository repository, PasswordHasher passwordHasher) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public void changer(String email, ChangePasswordCommand cmd) {
        Utilisateur utilisateur = repository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));

        if (!passwordHasher.matches(cmd.ancienMotDePasse(), utilisateur.getMotDePasse())) {
            throw new BusinessException("L'ancien mot de passe est incorrect");
        }
        if (!cmd.nouveauMotDePasse().equals(cmd.confirmation())) {
            throw new BusinessException("La confirmation ne correspond pas au nouveau mot de passe");
        }
        if (cmd.nouveauMotDePasse().equals(cmd.ancienMotDePasse())) {
            throw new BusinessException("Le nouveau mot de passe doit être différent de l'ancien");
        }

        utilisateur.setMotDePasse(passwordHasher.hash(cmd.nouveauMotDePasse()));
        repository.save(utilisateur);
    }
}
