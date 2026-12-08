package com.example.projet_mission.personnel.domain.factory;

import com.example.projet_mission.personnel.domain.model.ChefDeParc;
import com.example.projet_mission.personnel.domain.model.Directeur;
import com.example.projet_mission.personnel.domain.model.DirecteurLogistique;
import com.example.projet_mission.personnel.domain.model.Personnel;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.user.domain.model.Role;


public class PersonnelFactory {
    public static Personnel creer(Role role) {
        if (role == null) throw new BusinessException("Le rôle est obligatoire");
        return switch (role) {
            case CHEF_DE_PARC -> new ChefDeParc();
            case DIRECTEUR -> new Directeur();
            case DIRECTEUR_LOGISTIQUE -> new DirecteurLogistique();
            case CHAUFFEUR -> throw new BusinessException("CHAUFFEUR n'est pas un Personnel.");
        };
    }
}
