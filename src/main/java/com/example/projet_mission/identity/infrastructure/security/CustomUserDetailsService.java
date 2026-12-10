package com.example.projet_mission.identity.infrastructure.security;

import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Fournit a Spring Security le compte correspondant a l'email porte par le JWT.
 *
 * Le hash du mot de passe provient de IdentifiantsCompte : il n'entre pas dans le
 * modele de profil Utilisateur, donc il ne peut pas etre serialise par accident
 * dans une reponse d'API.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository repository;

    public CustomUserDetailsService(UtilisateurRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        IdentifiantsCompte identifiants = repository.findIdentifiantsParEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + email));

        return User.withUsername(identifiants.email())
                .password(identifiants.hashMotDePasse())
                .authorities("ROLE_" + identifiants.role().name())
                .build();
    }
}
