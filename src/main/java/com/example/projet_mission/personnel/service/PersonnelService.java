package com.example.projet_mission.personnel.service;


import com.example.projet_mission.personnel.dto.PersonnelRequest;
import com.example.projet_mission.personnel.dto.PersonnelResponse;
import com.example.projet_mission.personnel.entity.Personnel;
import com.example.projet_mission.personnel.factory.PersonnelFactory;
import com.example.projet_mission.personnel.mapper.PersonnelMapper;
import com.example.projet_mission.personnel.repository.PersonnelRepository;
import com.example.projet_mission.shared.NotFoundException;
import com.example.projet_mission.shared.validator.UtilisateurValidator;
import com.example.projet_mission.user.service.UniciteService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class PersonnelService {

    private final PersonnelRepository personnelRepository;
    private final PersonnelFactory personnelFactory;
    private final PersonnelMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final UtilisateurValidator utilisateurValidator;
    private final UniciteService uniciteService;

    public PersonnelService(PersonnelRepository personnelRepository,
                            PersonnelFactory personnelFactory,
                            PersonnelMapper mapper,
                            PasswordEncoder passwordEncoder,
                            UtilisateurValidator utilisateurValidator,
                            UniciteService uniciteService) {
        this.personnelRepository = personnelRepository;
        this.personnelFactory = personnelFactory;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
        this.utilisateurValidator = utilisateurValidator;
        this.uniciteService = uniciteService;
    }

    // ============================================================
    // 1. LISTER
    // ============================================================
    @Transactional(readOnly = true)
    public List<PersonnelResponse> listerTous() {
        return personnelRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // 2. TROUVER PAR ID
    // ============================================================
    @Transactional(readOnly = true)
    public PersonnelResponse trouverParId(Long id) {
        return mapper.toResponse(chargerOuEchouer(id));
    }

    // ============================================================
    // 3. AJOUTER
    // ============================================================
    @Transactional
    public PersonnelResponse ajouter(PersonnelRequest request) {
        utilisateurValidator.validerChampsObligatoires(
                request.getNom(), request.getPrenom(),
                request.getCin(), request.getEmail(),
                request.getMotDePasse()
        );

        uniciteService.verifierCinDisponible(request.getCin());
        uniciteService.verifierEmailDisponible(request.getEmail());

        Personnel personnel = personnelFactory.creer(request.getRole());
        remplirPourCreation(request, personnel);

        return mapper.toResponse(personnelRepository.save(personnel));
    }

    // ============================================================
    // 4. MODIFIER
    // ============================================================
    @Transactional
    public PersonnelResponse modifier(Long id, PersonnelRequest request) {
        Personnel personnel = chargerOuEchouer(id);

        utilisateurValidator.validerChampsModification(
                request.getNom(), request.getPrenom());

        uniciteService.verifierUniciteModification(
                personnel.getCin(), personnel.getEmail(),
                request.getCin(), request.getEmail());

        mettreAJour(request, personnel);
        return mapper.toResponse(personnelRepository.save(personnel));
    }

    // ============================================================
    // 5. SUPPRIMER
    // ============================================================
    @Transactional
    public void supprimer(Long id) {
        Personnel personnel = chargerOuEchouer(id);
        personnelRepository.delete(personnel);
    }

    // ============================================================
    // HELPERS PRIVÉS
    // ============================================================
    private Personnel chargerOuEchouer(Long id) {
        return personnelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Personnel introuvable: " + id));
    }

    private void remplirPourCreation(PersonnelRequest request, Personnel personnel) {
        appliquerChampsCommuns(request, personnel);
        personnel.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
    }

    private void mettreAJour(PersonnelRequest request, Personnel personnel) {
        appliquerChampsCommuns(request, personnel);
        if (request.getMotDePasse() != null && !request.getMotDePasse().isBlank()) {
            personnel.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        }
    }

    private void appliquerChampsCommuns(PersonnelRequest request, Personnel personnel) {
        personnel.setNom(request.getNom());
        personnel.setPrenom(request.getPrenom());
        personnel.setCin(request.getCin());
        personnel.setEmail(request.getEmail());
        personnel.setTelephone(request.getTelephone());
    }
}