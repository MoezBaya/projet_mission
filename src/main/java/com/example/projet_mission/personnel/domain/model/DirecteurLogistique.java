package com.example.projet_mission.personnel.domain.model;


import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorValue("PERSONNEL")
@Getter
@NoArgsConstructor
public class DirecteurLogistique extends Personnel {

    @Override
    public Role getRole() {
        return Role.DIRECTEUR_LOGISTIQUE;
    }

}
