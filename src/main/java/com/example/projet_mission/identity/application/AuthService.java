package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.LoginCommand;
import com.example.projet_mission.identity.application.command.LoginResult;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.TokenIssuer;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.domain.exception.UnauthorizedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private static final String IDENTIFIANTS_INVALIDES = "Email ou mot de passe incorrect";

    private final UtilisateurRepository repository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;

    public AuthService(UtilisateurRepository repository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
    }

    @Transactional(readOnly = true)
    public LoginResult login(LoginCommand cmd) {
        String email = cmd.email().trim().toLowerCase(Locale.ROOT);

        // Même message que le compte existe ou non : on ne révèle pas quels emails sont enregistrés.
        Utilisateur utilisateur = repository.findByEmail(email)
                .filter(u -> passwordHasher.matches(cmd.motDePasse(), u.getMotDePasse()))
                .orElseThrow(() -> new UnauthorizedException(IDENTIFIANTS_INVALIDES));

        return new LoginResult(tokenIssuer.emettre(utilisateur), utilisateur);
    }
}
