package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.personnel.domain.model.*;
import com.example.projet_mission.personnel.infrastructure.web.PersonnelResponse;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.user.domain.model.Role;
import org.springframework.stereotype.Component;

@Component
public class PersonnelMapper {

    // ============================================================
    // Domain -> JPA Entity
    // ============================================================
    public PersonnelJpaEntity toJpaEntity(Personnel p) {
        PersonnelJpaEntity e;

        if (p instanceof ChefDeParc) {
            e = new ChefDeParcJpaEntity();
        } else if (p instanceof DirecteurLogistique) {
            e = new DirecteurLogistiqueJpaEntity();
        } else if (p instanceof Directeur) {
            e = new DirecteurJpaEntity();
        } else {
            throw new BusinessException("Type de Personnel inconnu: " + p.getClass());
        }

        e.setId(p.getId());
        e.setNom(p.getNom());
        e.setPrenom(p.getPrenom());
        e.setCin(p.getCin());
        e.setEmail(p.getEmail());
        e.setTelephone(p.getTelephone());
        e.setMotDePasse(p.getMotDePasse());
        return e;
    }

    // ============================================================
    // JPA Entity -> Domain
    // ============================================================
    public Personnel toDomain(PersonnelJpaEntity e) {
        Personnel p;

        if (e instanceof ChefDeParcJpaEntity) {
            p = new ChefDeParc();
        } else if (e instanceof DirecteurLogistiqueJpaEntity) {
            p = new DirecteurLogistique();
        } else if (e instanceof DirecteurJpaEntity) {
            p = new Directeur();
        } else {
            throw new BusinessException("Type de PersonnelJpaEntity inconnu: " + e.getClass());
        }

        p.setId(e.getId());
        p.setNom(e.getNom());
        p.setPrenom(e.getPrenom());
        p.setCin(e.getCin());
        p.setEmail(e.getEmail());
        p.setTelephone(e.getTelephone());
        p.setMotDePasse(e.getMotDePasse());
        return p;
    }

    // ============================================================
    // Domain -> Response DTO
    // ============================================================
    public PersonnelResponse toResponse(Personnel p) {
        return new PersonnelResponse(
                p.getId(),
                p.getNom(),
                p.getPrenom(),
                p.getCin(),
                p.getEmail(),
                p.getTelephone(),
                p.getRole().name()
        );
    }
}