package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.Utilisateur;
import org.springframework.stereotype.Component;

/**
 * Conversion entre l'entite de persistance et le modele de domaine.
 * Le hash du mot de passe n'est pas converti : il ne fait pas partie du domaine.
 */
@Component
public class UtilisateurMapper {

    public UtilisateurJpaEntity toEntity(Utilisateur u) {
        UtilisateurJpaEntity e = new UtilisateurJpaEntity();
        e.setId(u.getId());
        e.setNom(u.getNom());
        e.setPrenom(u.getPrenom());
        e.setCin(u.getCin());
        e.setEmail(u.getEmail());
        e.setTelephone(u.getTelephone());
        e.setRole(u.getRole());
        return e;
    }

    public Utilisateur toDomain(UtilisateurJpaEntity e) {
        Utilisateur u = new Utilisateur();
        u.setId(e.getId());
        u.setNom(e.getNom());
        u.setPrenom(e.getPrenom());
        u.setCin(e.getCin());
        u.setEmail(e.getEmail());
        u.setTelephone(e.getTelephone());
        u.setRole(e.getRole());
        return u;
    }
}
