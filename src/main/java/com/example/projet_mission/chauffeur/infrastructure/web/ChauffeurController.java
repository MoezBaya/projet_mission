package com.example.projet_mission.chauffeur.infrastructure.web;

import com.example.projet_mission.chauffeur.application.ChauffeurService;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.ChauffeurCreateRequest;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.ChauffeurResponse;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.ChauffeurUpdateRequest;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.DisponibiliteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/api/chauffeurs")
public class ChauffeurController {

    private final ChauffeurService service;

    public ChauffeurController(ChauffeurService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE','CHEF_DE_PARC')")
    public List<ChauffeurResponse> lister() {
        return service.lister().stream().map(ChauffeurResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE','CHEF_DE_PARC')")
    public ChauffeurResponse trouver(@PathVariable Long id) {
        return ChauffeurResponse.from(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public ChauffeurResponse creer(@Valid @RequestBody ChauffeurCreateRequest request) {
        return ChauffeurResponse.from(service.creer(request.toCommand()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public ChauffeurResponse modifier(@PathVariable Long id, @Valid @RequestBody ChauffeurUpdateRequest request) {
        return ChauffeurResponse.from(service.modifier(id, request.toCommand()));
    }

    @PatchMapping("/{id}/disponibilite")
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public ChauffeurResponse changerDisponibilite(@PathVariable Long id,
                                                  @Valid @RequestBody DisponibiliteRequest request) {
        return ChauffeurResponse.from(service.changerDisponibilite(id, request.disponible()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
