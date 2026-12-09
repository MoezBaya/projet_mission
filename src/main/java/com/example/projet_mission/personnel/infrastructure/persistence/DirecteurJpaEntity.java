package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "directeur")
@DiscriminatorValue("DIRECTEUR")
@NoArgsConstructor
public class DirecteurJpaEntity extends PersonnelJpaEntity {

    @Override
    public Role getRole() {
        return Role.DIRECTEUR;
    }
}
