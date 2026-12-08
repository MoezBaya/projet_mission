package com.example.projet_mission.user.service;

import com.example.projet_mission.shared.security.JwtService;
import com.example.projet_mission.shared.validator.UtilisateurValidator;
import com.example.projet_mission.user.dto.ChangerPasswordRequest;
import com.example.projet_mission.user.dto.UtilisateurProfileResponse;
import com.example.projet_mission.user.dto.UtilisateurRequest;
import com.example.projet_mission.user.dto.UtilisateurResponse;
import com.example.projet_mission.user.entity.Utilisateur;
import com.example.projet_mission.user.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private static final Logger log = LoggerFactory.getLogger(UtilisateurService.class);
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UtilisateurValidator utilisateurValidator;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurResponse login(UtilisateurRequest request) {
        log.info("Tentative de login: {}", request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()
                )
        );

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        String token = jwtService.generateToken(utilisateur);
        log.info("Login réussi: {}", request.getEmail());

        return new UtilisateurResponse(
                token,
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole()
        );
    }

    public void logout() {
    }

    public UtilisateurProfileResponse modifierProfile(UtilisateurRequest request, Authentication authentication) {

        String email = authentication.getName();
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable : " + email
                ));

        // 2. Valider les champs obligatoires
        utilisateurValidator.validerChampsModification(
                request.getNom(),
                request.getPrenom()
        );

        // 3. Modifier les informations
        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());

        // 4. Enregistrer
        Utilisateur utilisateurModifie =
                utilisateurRepository.save(utilisateur);

        // 5. Retourner la réponse
        return new UtilisateurProfileResponse(
                utilisateurModifie.getId(),
                utilisateurModifie.getNom(),
                utilisateurModifie.getPrenom(),
                utilisateurModifie.getEmail(),
                utilisateurModifie.getRole()
        );
    }

    public UtilisateurResponse voirProfile(Authentication authentication) {
        String email = authentication.getName() ;
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
        return new UtilisateurResponse(
                null ,
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole()
        );
    }


    public void changerPassword(ChangerPasswordRequest request, Authentication authentication) {

        String email = authentication.getName();
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable : " + email
                ));


        utilisateurValidator.validerChangementPassword(
                request.getAncienPassword(),
                request.getNouveauPassword(),
                request.getConfirmationPassword()
        );

        if (!passwordEncoder.matches(
                request.getAncienPassword(),
                utilisateur.getMotDePasse())) {

            throw new BadCredentialsException(
                    "Ancien mot de passe incorrect"
            );
        }
        // 4. Crypter le nouveau mot de passe
        String nouveauPassword = passwordEncoder.encode(request.getNouveauPassword());

        utilisateur.setMotDePasse(nouveauPassword);
        utilisateurRepository.save(utilisateur);
    }



}
