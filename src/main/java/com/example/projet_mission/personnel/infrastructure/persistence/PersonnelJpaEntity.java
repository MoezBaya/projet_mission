package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.user.infrastructure.persistence.UtilisateurJpaEntity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("PERSONNEL")
@Getter @Setter @NoArgsConstructor
public abstract class PersonnelJpaEntity extends UtilisateurJpaEntity {

}
