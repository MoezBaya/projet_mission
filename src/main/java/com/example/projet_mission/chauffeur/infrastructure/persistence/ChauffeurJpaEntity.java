package com.example.projet_mission.chauffeur.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import com.example.projet_mission.user.infrastructure.persistence.UtilisateurJpaEntity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("CHAUFFEUR")
@Getter @Setter @NoArgsConstructor
public class ChauffeurJpaEntity extends UtilisateurJpaEntity {

    private String numeroPermis;
    private String categoriePermis;
    private LocalDate datePermis;
    private boolean disponibilite;

    @Override
    public Role getRole() {
        return Role.CHAUFFEUR;
    }
}
