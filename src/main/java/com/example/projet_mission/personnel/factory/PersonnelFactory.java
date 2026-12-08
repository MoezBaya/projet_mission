package com.example.projet_mission.personnel.factory;

import com.example.projet_mission.personnel.entity.ChefDeParc;
import com.example.projet_mission.personnel.entity.Directeur;
import com.example.projet_mission.personnel.entity.DirecteurLogistique;
import com.example.projet_mission.personnel.entity.Personnel;
import com.example.projet_mission.shared.exception.BusinessException;
import com.example.projet_mission.user.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class PersonnelFactory {

    public Personnel creer(Role role) {
        if (role == null)
            throw new BusinessException("Le rôle est obligatoire");

        return switch (role) {
            case CHEF_DE_PARC        -> new ChefDeParc();
            case DIRECTEUR           -> new Directeur();
            case DIRECTEUR_LOGISTIQUE -> new DirecteurLogistique();
            case CHAUFFEUR           -> throw new BusinessException(
                    "CHAUFFEUR n'est pas un Personnel. Utilisez /v1/api/chauffeur");
        };
    }
}
