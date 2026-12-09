package com.example.projet_mission.user.infrastructure.persistence;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.infrastructure.persistence.ChauffeurJpaEntity;
import com.example.projet_mission.personnel.domain.model.ChefDeParc;
import com.example.projet_mission.personnel.domain.model.Directeur;
import com.example.projet_mission.personnel.domain.model.DirecteurLogistique;
import com.example.projet_mission.personnel.infrastructure.persistence.ChefDeParcJpaEntity;
import com.example.projet_mission.personnel.infrastructure.persistence.DirecteurJpaEntity;
import com.example.projet_mission.personnel.infrastructure.persistence.DirecteurLogistiqueJpaEntity;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.user.domain.model.Utilisateur;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {

    // ============================================================
    // Domain -> JPA Entity
    // ============================================================
    public UtilisateurJpaEntity toJpaEntity(Utilisateur u) {
        UtilisateurJpaEntity e;

        if (u instanceof Chauffeur chauffeur) {
            ChauffeurJpaEntity c = new ChauffeurJpaEntity();
            c.setNumeroPermis(chauffeur.getNumeroPermis());
            c.setCategoriePermis(chauffeur.getCategoriePermis());
            c.setDatePermis(chauffeur.getDatePermis());
            c.setDisponibilite(chauffeur.isDisponibilite());
            e = c;
        } else {
            e = createJpaEntityFor(u.getRole().name());
        }

        e.setId(u.getId());
        e.setNom(u.getNom());
        e.setPrenom(u.getPrenom());
        e.setCin(u.getCin());
        e.setEmail(u.getEmail());
        e.setTelephone(u.getTelephone());
        e.setMotDePasse(u.getMotDePasse());
        return e;
    }

    // ============================================================
    // JPA Entity -> Domain
    // ============================================================
    public Utilisateur toDomain(UtilisateurJpaEntity e) {
        Utilisateur u;

        if (e instanceof ChauffeurJpaEntity chauffeur) {
            Chauffeur c = new Chauffeur();
            c.setNumeroPermis(chauffeur.getNumeroPermis());
            c.setCategoriePermis(chauffeur.getCategoriePermis());
            c.setDatePermis(chauffeur.getDatePermis());
            c.setDisponibilite(chauffeur.isDisponibilite());
            u = c;
        } else {
            u = createDomainFor(e.getRole().name());
        }

        u.setId(e.getId());
        u.setNom(e.getNom());
        u.setPrenom(e.getPrenom());
        u.setCin(e.getCin());
        u.setEmail(e.getEmail());
        u.setTelephone(e.getTelephone());
        u.setMotDePasse(e.getMotDePasse());
        return u;
    }

    // ============================================================
    // Factory JPA
    // ============================================================
    private UtilisateurJpaEntity createJpaEntityFor(String role) {
        return switch (role) {
            case "CHEF_DE_PARC" -> new ChefDeParcJpaEntity();
            case "DIRECTEUR" -> new DirecteurJpaEntity();
            case "DIRECTEUR_LOGISTIQUE" -> new DirecteurLogistiqueJpaEntity();
            case "CHAUFFEUR" -> new ChauffeurJpaEntity();
            default -> throw new BusinessException("Rôle inconnu: " + role);
        };
    }

    // ============================================================
    // Factory Domain
    // ============================================================
    private Utilisateur createDomainFor(String role) {
        return switch (role) {
            case "CHEF_DE_PARC" -> new ChefDeParc();
            case "DIRECTEUR" -> new Directeur();
            case "DIRECTEUR_LOGISTIQUE" -> new DirecteurLogistique();
            case "CHAUFFEUR" -> new Chauffeur();
            default -> throw new BusinessException("Rôle inconnu: " + role);
        };
    }
}