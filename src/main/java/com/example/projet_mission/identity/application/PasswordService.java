package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.ChangePasswordCommand;
import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.model.PolitiqueMotDePasse;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.config.SecurityProperties;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.shared.security.SecurityAuditLogger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Changement de mot de passe.
 *
 * Un changement de mot de passe revoque toutes les sessions ouvertes de ce compte :
 * sans cela, un refresh token vole resterait valide apres une remise a zero.
 */
@Service
public class PasswordService {

    private final UtilisateurRepository repository;
    private final PasswordHasher passwordHasher;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecurityProperties securityProperties;
    private final SecurityAuditLogger audit;
    private final Clock clock;

    public PasswordService(UtilisateurRepository repository,
                           PasswordHasher passwordHasher,
                           RefreshTokenRepository refreshTokenRepository,
                           SecurityProperties securityProperties,
                           SecurityAuditLogger audit,
                           Clock clock) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
        this.refreshTokenRepository = refreshTokenRepository;
        this.securityProperties = securityProperties;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    public void changer(String email, ChangePasswordCommand cmd) {
        String emailNormalise = email.trim().toLowerCase(Locale.ROOT);

        IdentifiantsCompte identifiants = repository.findIdentifiantsParEmail(emailNormalise)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));

        if (!passwordHasher.matches(cmd.ancienMotDePasse(), identifiants.hashMotDePasse())) {
            audit.evenement("PASSWORD_CHANGE", emailNormalise, null, "ANCIEN_INCORRECT");
            throw new BusinessException("L'ancien mot de passe est incorrect");
        }
        if (!cmd.nouveauMotDePasse().equals(cmd.confirmation())) {
            throw new BusinessException("La confirmation ne correspond pas au nouveau mot de passe");
        }
        if (cmd.nouveauMotDePasse().equals(cmd.ancienMotDePasse())) {
            throw new BusinessException("Le nouveau mot de passe doit etre different de l'ancien");
        }

        Utilisateur utilisateur = repository.findById(identifiants.utilisateurId())
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));

        PolitiqueMotDePasse.valider(cmd.nouveauMotDePasse(), securityProperties.passwordMinLength(),
                emailNormalise, utilisateur.getNom(), utilisateur.getPrenom());

        repository.save(utilisateur, passwordHasher.hash(cmd.nouveauMotDePasse()));

        // Toutes les sessions ouvertes sont invalidees.
        refreshTokenRepository.revoquerTous(identifiants.utilisateurId(), LocalDateTime.now(clock));
        audit.evenement("PASSWORD_CHANGE", emailNormalise, null, "SUCCES");
    }
}
