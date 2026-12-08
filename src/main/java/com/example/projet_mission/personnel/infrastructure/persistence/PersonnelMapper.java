package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.personnel.domain.model.*;
import com.example.projet_mission.personnel.infrastructure.web.PersonnelResponse;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.user.domain.model.Role;
import org.springframework.stereotype.Component;

@Component
public class PersonnelMapper {

    // Domain → JPA Entity
    public PersonnelJpaEntity toJpaEntity(Personnel p) {
        PersonnelJpaEntity e = createJpaEntityFor(p.getRole());
        e.setId(p.getId());
        e.setNom(p.getNom());
        e.setPrenom(p.getPrenom());
        e.setCin(p.getCin());
        e.setEmail(p.getEmail());
        e.setTelephone(p.getTelephone());
        e.setMotDePasse(p.getMotDePasse());
        return e;
    }

    // JPA Entity → Domain
    public Personnel toDomain(PersonnelJpaEntity e) {
        Personnel p = createDomainFor(e.getRole());
        p.setId(e.getId());
        p.setNom(e.getNom());
        p.setPrenom(e.getPrenom());
        p.setCin(e.getCin());
        p.setEmail(e.getEmail());
        p.setTelephone(e.getTelephone());
        p.setMotDePasse(e.getMotDePasse());
        return p;
    }

    // Domain → Response DTO
    public PersonnelResponse toResponse(Personnel p) {
        return new PersonnelResponse(
                p.getId(), p.getNom(), p.getPrenom(),
                p.getCin(), p.getEmail(), p.getTelephone(),
                p.getRole().name()
        );
    }

    private PersonnelJpaEntity createJpaEntityFor(Role role) {
        return switch (role) {
            case CHEF_DE_PARC -> new ChefDeParcJpaEntity();
            case DIRECTEUR -> new DirecteurJpaEntity();
            case DIRECTEUR_LOGISTIQUE -> new DirecteurLogistiqueJpaEntity();
            case CHAUFFEUR -> throw new BusinessException("CHAUFFEUR n'est pas un Personnel");
        };
    }

    private Personnel createDomainFor(Role role) {
        return switch (role) {
            case CHEF_DE_PARC -> new ChefDeParc();
            case DIRECTEUR -> new Directeur();
            case DIRECTEUR_LOGISTIQUE -> new DirecteurLogistique();
            case CHAUFFEUR -> throw new BusinessException("CHAUFFEUR n'est pas un Personnel");
        };
    }
}