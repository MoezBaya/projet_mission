package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CHEF_DE_PARC")
public class ChefDeParcJpaEntity extends PersonnelJpaEntity {
    @Override
    public Role getRole() {
        return null;
    }
}
