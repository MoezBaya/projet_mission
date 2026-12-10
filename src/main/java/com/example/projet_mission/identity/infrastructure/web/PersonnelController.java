package com.example.projet_mission.identity.infrastructure.web;

import com.example.projet_mission.identity.application.PersonnelService;
import com.example.projet_mission.identity.infrastructure.web.dto.PersonnelCreateRequest;
import com.example.projet_mission.identity.infrastructure.web.dto.PersonnelResponse;
import com.example.projet_mission.identity.infrastructure.web.dto.PersonnelUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/api/personnel")
public class PersonnelController {

    private final PersonnelService service;

    public PersonnelController(PersonnelService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public List<PersonnelResponse> lister() {
        return service.lister().stream().map(PersonnelResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public PersonnelResponse trouver(@PathVariable Long id) {
        return PersonnelResponse.from(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DIRECTEUR')")
    public PersonnelResponse creer(@Valid @RequestBody PersonnelCreateRequest request) {
        return PersonnelResponse.from(service.creer(request.toCommand()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTEUR')")
    public PersonnelResponse modifier(@PathVariable Long id, @Valid @RequestBody PersonnelUpdateRequest request,
                                      Authentication authentication) {
        return PersonnelResponse.from(service.modifier(id, request.toCommand(), authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('DIRECTEUR')")
    public void supprimer(@PathVariable Long id, Authentication authentication) {
        service.supprimer(id, authentication.getName());
    }
}
