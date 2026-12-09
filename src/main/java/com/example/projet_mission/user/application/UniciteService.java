package com.example.projet_mission.user.application;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.user.domain.port.UtilisateurRepository;
import org.springframework.stereotype.Service;

@Service
public class UniciteService {

    private final UtilisateurRepository utilisateurRepository;

    public UniciteService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public void verifierCinDisponible(Integer cin) {
        if (utilisateurRepository.existsByCin(cin))
            throw new BusinessException("Un utilisateur avec ce CIN existe déjà");
    }

    public void verifierEmailDisponible(String email) {
        if (utilisateurRepository.existsByEmail(email))
            throw new BusinessException("Un utilisateur avec cet email existe déjà");
    }

    public void verifierUniciteModification(Integer ancienCin, String ancienEmail,
                                            Integer nouveauCin, String nouveauEmail) {
        if (!ancienCin.equals(nouveauCin)) verifierCinDisponible(nouveauCin);
        if (!ancienEmail.equals(nouveauEmail)) verifierEmailDisponible(nouveauEmail);
    }

    public void verifierTelephoneDisponible(String telephone) {
        if (utilisateurRepository.existsByTelephone(telephone))
            throw new BusinessException("Un utilisàteur àvec cet telephone existe dejà");
    }
}