package com.example.projet_mission.user.application;

import com.example.projet_mission.shared.security.JwtService;
import com.example.projet_mission.user.domain.model.Utilisateur;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import com.example.projet_mission.user.infrastructure.web.dto.LoginRequest;
import com.example.projet_mission.user.infrastructure.web.dto.LoginResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;  // ✅ Port
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthentificationService(UtilisateurRepository utilisateurRepository,
                                   AuthenticationManager authenticationManager,
                                   JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        // 1. Authentifier via Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        // 2. Charger l'utilisateur (Domain, pas entity)
        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        // 3. Générer le token (UserDetails + role)
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .authorities("ROLE_" + utilisateur.getRole().name())
                .build();

        String token = jwtService.generateToken(userDetails, utilisateur.getRole().name());

        // 4. Retourner la réponse
        return new LoginResponse(
                token,
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole().name()
        );
    }

    public void logout() {
        // JWT stateless : le client supprime le token
        // Optionnel : blacklist côté serveur (Redis) si besoin
    }
}
