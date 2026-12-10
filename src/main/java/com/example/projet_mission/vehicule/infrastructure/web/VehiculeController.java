package com.example.projet_mission.vehicule.infrastructure.web;

import com.example.projet_mission.vehicule.application.VehiculeService;
import com.example.projet_mission.vehicule.infrastructure.web.dto.StatutVehiculeRequest;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeRequest;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeResponse;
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
@RequestMapping("/v1/api/vehicules")
public class VehiculeController {

    private final VehiculeService service;

    public VehiculeController(VehiculeService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE','CHEF_DE_PARC')")
    public List<VehiculeResponse> lister() {
        return service.lister().stream().map(VehiculeResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR','DIRECTEUR_LOGISTIQUE','CHEF_DE_PARC')")
    public VehiculeResponse trouver(@PathVariable Long id) {
        return VehiculeResponse.from(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DIRECTEUR','CHEF_DE_PARC')")
    public VehiculeResponse creer(@Valid @RequestBody VehiculeRequest request) {
        return VehiculeResponse.from(service.creer(request.toCommand()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR','CHEF_DE_PARC')")
    public VehiculeResponse modifier(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return VehiculeResponse.from(service.modifier(id, request.toCommand()));
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('DIRECTEUR','CHEF_DE_PARC')")
    public VehiculeResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutVehiculeRequest request) {
        return VehiculeResponse.from(service.changerStatut(id, request.statut()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('DIRECTEUR','CHEF_DE_PARC')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
