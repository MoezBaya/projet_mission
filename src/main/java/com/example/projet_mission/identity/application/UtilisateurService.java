package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.CreerUtilisateurCommand;
import com.example.projet_mission.identity.application.command.ModifierProfileCommand;
import com.example.projet_mission.identity.application.command.ModifierUtilisateurCommand;
import com.example.projet_mission.identity.domain.model.PolitiqueMotDePasse;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.config.SecurityProperties;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Point d'entree unique pour creer / modifier / supprimer un compte, quel que soit son role.
 * Les autres services (personnel, chauffeur) s'appuient dessus et ajoutent leurs propres regles.
 */
@Service
public class UtilisateurService {

    private final UtilisateurRepository repository;
    private final PasswordHasher passwordHasher;
    private final SecurityProperties securityProperties;

    public UtilisateurService(UtilisateurRepository repository,
                               PasswordHasher passwordHasher,
                               SecurityProperties securityProperties) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
        this.securityProperties = securityProperties;
    }

    @Transactional
    public Utilisateur creer(CreerUtilisateurCommand cmd) {
        String email = normaliser(cmd.email());
        verifierUnicite(cmd.cin(), email, cmd.telephone(), null);
        PolitiqueMotDePasse.valider(cmd.motDePasse(), securityProperties.passwordMinLength(),
                email, cmd.nom(), cmd.prenom());

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(cmd.nom());
        utilisateur.setPrenom(cmd.prenom());
        utilisateur.setCin(cmd.cin());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(cmd.telephone());
        utilisateur.setRole(cmd.role());
        return repository.save(utilisateur, passwordHasher.hash(cmd.motDePasse()));
    }

    @Transactional
    public Utilisateur modifier(Long id, ModifierUtilisateurCommand cmd) {
        Utilisateur utilisateur = trouver(id);
        String email = normaliser(cmd.email());
        verifierUnicite(cmd.cin(), email, cmd.telephone(), id);

        utilisateur.setNom(cmd.nom());
        utilisateur.setPrenom(cmd.prenom());
        utilisateur.setCin(cmd.cin());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(cmd.telephone());
        if (cmd.role() != null) {
            utilisateur.setRole(cmd.role());
        }

        String hash = null;
        if (cmd.motDePasse() != null && !cmd.motDePasse().isBlank()) {
            PolitiqueMotDePasse.valider(cmd.motDePasse(), securityProperties.passwordMinLength(),
                    email, cmd.nom(), cmd.prenom());
            hash = passwordHasher.hash(cmd.motDePasse());
        }
        // hash null : le hash existant est conserve par l'adaptateur.
        return repository.save(utilisateur, hash);
    }

    @Transactional
    public Utilisateur modifierProfil(Long id, ModifierProfileCommand cmd) {
        Utilisateur utilisateur = trouver(id);
        if (repository.existsByTelephone(cmd.telephone(), id)) {
            throw new ConflictException("Un utilisateur avec ce telephone existe deja");
        }
        utilisateur.mettreAJourProfil(cmd.nom(), cmd.prenom(), cmd.telephone());
        return repository.save(utilisateur, null);
    }

    @Transactional
    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Utilisateur trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public Utilisateur trouverParEmail(String email) {
        return repository.findByEmail(normaliser(email))
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> trouverParIds(Collection<Long> ids) {
        return repository.findAllByIds(ids);
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> listerPersonnel() {
        return repository.findAllByRoleNot(Role.CHAUFFEUR);
    }

    private void verifierUnicite(String cin, String email, String telephone, Long idExclu) {
        if (repository.existsByCin(cin, idExclu)) {
            throw new ConflictException("Un utilisateur avec ce CIN existe deja");
        }
        if (repository.existsByEmail(email, idExclu)) {
            throw new ConflictException("Un utilisateur avec cet email existe deja");
        }
        if (repository.existsByTelephone(telephone, idExclu)) {
            throw new ConflictException("Un utilisateur avec ce telephone existe deja");
        }
    }

    private static String normaliser(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
