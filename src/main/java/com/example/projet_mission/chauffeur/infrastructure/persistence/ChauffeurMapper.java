package com.example.projet_mission.chauffeur.infrastructure.persistence;

import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import org.springframework.stereotype.Component;

@Component
public class ChauffeurMapper {

    public ChauffeurJpaEntity toEntity(Chauffeur c) {
        ChauffeurJpaEntity e = new ChauffeurJpaEntity();
        e.setId(c.getId());
        e.setUtilisateurId(c.getUtilisateurId());
        e.setNumeroPermis(c.getNumeroPermis());
        e.setCategoriePermis(c.getCategoriePermis());
        e.setDatePermis(c.getDatePermis());
        e.setDisponible(c.isDisponible());
        return e;
    }

    public Chauffeur toDomain(ChauffeurJpaEntity e) {
        Chauffeur c = new Chauffeur();
        c.setId(e.getId());
        c.setUtilisateurId(e.getUtilisateurId());
        c.modifierPermis(e.getNumeroPermis(), e.getCategoriePermis(), e.getDatePermis());
        c.setDisponible(e.isDisponible());
        return c;
    }
}
