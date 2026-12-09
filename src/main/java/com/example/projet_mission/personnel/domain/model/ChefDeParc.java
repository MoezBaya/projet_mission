package com.example.projet_mission.personnel.domain.model;


import com.example.projet_mission.user.domain.model.Role;



public class ChefDeParc extends Personnel {
    @Override
    public Role getRole() {
        return Role.CHEF_DE_PARC;
    }
}
