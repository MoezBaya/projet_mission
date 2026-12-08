package com.example.projet_mission.personnel.entity;

import com.example.projet_mission.user.enums.Role;
import jakarta.persistence.Entity;

@Entity
public class Directeur extends Personnel {
    @Override
    public Role getRole() {
        return Role.DIRECTEUR;
    }
}
