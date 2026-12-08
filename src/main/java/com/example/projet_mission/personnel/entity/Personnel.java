package com.example.projet_mission.personnel.entity;

import com.example.projet_mission.user.entity.Utilisateur;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorValue("PERSONNEL")
@NoArgsConstructor
@Getter
public abstract class Personnel extends Utilisateur {

}
