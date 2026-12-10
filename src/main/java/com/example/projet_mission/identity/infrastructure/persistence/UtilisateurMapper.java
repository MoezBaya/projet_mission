package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.Utilisateur;
import org.springframework.stereotype.Component;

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
        e.setMotDePasse(u.getMotDePasse());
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
        u.setMotDePasse(e.getMotDePasse());
        u.setRole(e.getRole());
        return u;
    }
}
