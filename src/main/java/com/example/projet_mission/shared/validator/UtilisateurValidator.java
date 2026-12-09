package com.example.projet_mission.shared.validator;


import com.example.projet_mission.shared.domain.exception.BusinessException;
import org.springframework.stereotype.Component;



@Component
public class UtilisateurValidator {

    public void validerChampsObligatoires(String nom, String prenom,
                                          Integer cin, String email, String telephone,String motDePasse) {
        if (nom == null || nom.isBlank())
            throw new BusinessException("Le nom est obligatoire");
        if (prenom == null || prenom.isBlank())
            throw new BusinessException("Le prénom est obligatoire");
        if (cin == null)
            throw new BusinessException("Le CIN est obligatoire");
        if (email == null || email.isBlank())
            throw new BusinessException("L'email est obligatoire");
        if (motDePasse == null || motDePasse.length() < 6)
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères");
        if (telephone == null || telephone.isBlank()) throw new BusinessException("L'telephone est obligatoire");
    }

    public void validerChampsModification(String nom, String prenom , String telephone) {
        if (nom == null || nom.isBlank())
            throw new BusinessException("Le nom est obligatoire");
        if (prenom == null || prenom.isBlank())
            throw new BusinessException("Le prénom est obligatoire");
    }

    public void validerChangementPassword(String ancien, String nouveau, String confirmation) {
        if (ancien == null || ancien.isBlank())
            throw new BusinessException("L'ancien mot de passe est obligatoire");
        if (nouveau == null || nouveau.length() < 6)
            throw new BusinessException("Le nouveau mot de passe doit contenir au moins 6 caractères");
        if (!nouveau.equals(confirmation))
            throw new BusinessException("Les mots de passe ne correspondent pas");
        if (ancien.equals(nouveau))
            throw new BusinessException("Le nouveau mot de passe doit être différent de l'ancien");
    }


}
