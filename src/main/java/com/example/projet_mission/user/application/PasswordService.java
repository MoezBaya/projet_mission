package com.example.projet_mission.user.application;

import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.shared.validator.UtilisateurValidator;
import com.example.projet_mission.user.domain.model.Utilisateur;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import com.example.projet_mission.user.infrastructure.web.dto.ChangerPasswordRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurValidator validator;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(UtilisateurRepository utilisateurRepository,
                           UtilisateurValidator validator,
                           PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void changerPassword(String email, ChangerPasswordRequest request) {
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + email));

        validator.validerChangementPassword(
                request.getAncienPassword(),
                request.getNouveauPassword(),
                request.getConfirmationPassword());

        if (!passwordEncoder.matches(request.getAncienPassword(), u.getMotDePasse())) {
            throw new BadCredentialsException("Ancien mot de passe incorrect");
        }

        u.setMotDePasse(passwordEncoder.encode(request.getNouveauPassword()));
        utilisateurRepository.save(u);
    }
}