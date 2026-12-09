package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import com.example.projet_mission.user.infrastructure.persistence.UtilisateurJpaEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "personnel")
@Getter @Setter @NoArgsConstructor
public abstract class PersonnelJpaEntity extends UtilisateurJpaEntity {

    @Override
    public abstract Role getRole();
}
