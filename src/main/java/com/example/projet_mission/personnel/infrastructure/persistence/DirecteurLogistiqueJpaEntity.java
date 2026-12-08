package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DIRECTEUR_LOGISTIQUE")
public class DirecteurLogistiqueJpaEntity extends PersonnelJpaEntity {
    @Override
    public Role getRole() {
        return null;
    }
}
