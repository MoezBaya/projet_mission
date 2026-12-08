package com.example.projet_mission.personnel.domain.model;


import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;


public class ChefDeParc extends Personnel {
    @Override
    public Role getRole() {
        return Role.CHEF_DE_PARC;
    }
}
