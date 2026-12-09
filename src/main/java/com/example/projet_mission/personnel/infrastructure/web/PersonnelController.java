package com.example.projet_mission.personnel.infrastructure.web;

import com.example.projet_mission.personnel.application.PersonnelService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/api/personnel")
public class PersonnelController {

    private final PersonnelService service;

    public PersonnelController(PersonnelService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<PersonnelResponse> listerTous() {
        return service.listerTous();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public PersonnelResponse trouverParId(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DIRECTEUR')")
    public PersonnelResponse ajouter(@RequestBody PersonnelRequest request ) {
        return service.ajouter(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTEUR')")
    public PersonnelResponse modifier(@PathVariable Long id, @RequestBody PersonnelRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('DIRECTEUR')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}