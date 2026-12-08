package com.example.projet_mission.chauffeur.entity;


import com.example.projet_mission.user.domain.model.Role;
import com.example.projet_mission.user.domain.model.Utilisateur;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DiscriminatorValue("CHAUFFEUR")
public class Chauffeur extends Utilisateur {

    private String numeroPermis;
    private String categoriePermis;
    private Date datePermis;
    private boolean disponibilite;

    @Override
    public Role getRole() {
        return Role.CHAUFFEUR;
    }
}
