package com.example.projet_mission.personnel.application;

import com.example.projet_mission.personnel.domain.factory.PersonnelFactory;
import com.example.projet_mission.personnel.domain.model.Personnel;
import com.example.projet_mission.personnel.domain.port.PersonnelRepository;
import com.example.projet_mission.personnel.infrastructure.persistence.PersonnelMapper;
import com.example.projet_mission.personnel.infrastructure.web.PersonnelRequest;
import com.example.projet_mission.personnel.infrastructure.web.PersonnelResponse;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.shared.validator.UtilisateurValidator;
import com.example.projet_mission.user.application.UniciteService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonnelService {

    private final PersonnelRepository repository;
    private final PersonnelMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final UtilisateurValidator validator;
    private final UniciteService uniciteService;

    public PersonnelService(PersonnelRepository repository, PersonnelMapper mapper,
                            PasswordEncoder passwordEncoder, UtilisateurValidator validator,
                            UniciteService uniciteService) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
        this.uniciteService = uniciteService;
    }

    @Transactional(readOnly = true)
    public List<PersonnelResponse> listerTous() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PersonnelResponse trouverParId(Long id) {
        return mapper.toResponse(chargerOuEchouer(id));
    }

    @Transactional
    public PersonnelResponse ajouter(PersonnelRequest request) {
        validator.validerChampsObligatoires(request.getNom(), request.getPrenom(),
                request.getCin(), request.getEmail(), request.getTelephone(), request.getMotDePasse());

        uniciteService.verifierCinDisponible(request.getCin());
        uniciteService.verifierEmailDisponible(request.getEmail());
        uniciteService.verifierTelephoneDisponible(request.getTelephone());

        Personnel personnel = PersonnelFactory.creer(request.getRole());
        remplirPourCreation(request, personnel);
        return mapper.toResponse(repository.save(personnel));
    }

    @Transactional
    public PersonnelResponse modifier(Long id, PersonnelRequest request) {
        Personnel personnel = chargerOuEchouer(id);
        validator.validerChampsModification(request.getNom(), request.getPrenom() , request.getTelephone());
        uniciteService.verifierUniciteModification(personnel.getCin(), personnel.getEmail(),
                request.getCin(), request.getEmail());

        mettreAJour(request, personnel);
        return mapper.toResponse(repository.save(personnel));
    }

    @Transactional
    public void supprimer(Long id) {
        repository.delete(chargerOuEchouer(id));
    }

    private Personnel chargerOuEchouer(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Personnel introuvable: " + id));
    }

    private void remplirPourCreation(PersonnelRequest request, Personnel p) {
        appliquerChampsCommuns(request, p);
        p.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
    }

    private void mettreAJour(PersonnelRequest request, Personnel p) {
        appliquerChampsCommuns(request, p);
        if (request.getMotDePasse() != null && !request.getMotDePasse().isBlank()) {
            p.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        }
    }

    private void appliquerChampsCommuns(PersonnelRequest request, Personnel p) {
        p.setNom(request.getNom());
        p.setPrenom(request.getPrenom());
        p.setCin(request.getCin());
        p.setEmail(request.getEmail());
        p.setTelephone(request.getTelephone());
    }
}