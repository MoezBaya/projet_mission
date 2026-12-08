package com.example.projet_mission.personnel.domain.model;


import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.Entity;

@Entity
public class Directeur extends Personnel {
    @Override
    public Role getRole() {
        return Role.DIRECTEUR;
    }
}
