package com.example.projet_mission.identity.infrastructure.bootstrap;

import com.example.projet_mission.identity.application.UtilisateurService;
import com.example.projet_mission.identity.application.command.CreerUtilisateurCommand;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Crée le premier directeur au démarrage s'il n'en existe aucun, pour pouvoir ensuite créer les autres comptes.
 * Actif uniquement si les variables d'environnement suivantes sont définies :
 * BOOTSTRAP_DIRECTEUR_EMAIL, BOOTSTRAP_DIRECTEUR_PASSWORD, BOOTSTRAP_DIRECTEUR_CIN, BOOTSTRAP_DIRECTEUR_TELEPHONE.
 * Aucun mot de passe par défaut n'est stocké dans le code.
 */
@Component
public class DirecteurInitialInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DirecteurInitialInitializer.class);

    private final UtilisateurRepository repository;
    private final UtilisateurService utilisateurService;
    private final String email;
    private final String motDePasse;
    private final String cin;
    private final String telephone;

    public DirecteurInitialInitializer(UtilisateurRepository repository,
                                       UtilisateurService utilisateurService,
                                       @Value("${BOOTSTRAP_DIRECTEUR_EMAIL:}") String email,
                                       @Value("${BOOTSTRAP_DIRECTEUR_PASSWORD:}") String motDePasse,
                                       @Value("${BOOTSTRAP_DIRECTEUR_CIN:}") String cin,
                                       @Value("${BOOTSTRAP_DIRECTEUR_TELEPHONE:}") String telephone) {
        this.repository = repository;
        this.utilisateurService = utilisateurService;
        this.email = email;
        this.motDePasse = motDePasse;
        this.cin = cin;
        this.telephone = telephone;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || motDePasse.isBlank() || cin.isBlank() || telephone.isBlank()) {
            return;
        }
        if (repository.existsByRole(Role.DIRECTEUR)) {
            return;
        }
        utilisateurService.creer(new CreerUtilisateurCommand(
                "Admin", "Directeur", cin, email, telephone, motDePasse, Role.DIRECTEUR));
        log.info("Premier directeur créé : {}", email);
    }
}
