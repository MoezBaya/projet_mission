package com.example.projet_mission.personnel.entity;

import com.example.projet_mission.user.enums.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("CHEF_DE_PARC")
@NoArgsConstructor
@Getter
public class ChefDeParc extends Personnel {
    @Override
    public Role getRole() {
        return Role.CHEF_DE_PARC;
    }
}
