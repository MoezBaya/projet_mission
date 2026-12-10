package com.example.projet_mission.vehicule.application;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class VehiculeService {

    private final VehiculeRepository repository;

    public VehiculeService(VehiculeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Vehicule creer(VehiculeCommand cmd) {
        String immatriculation = normaliser(cmd.immatriculation());
        verifierImmatriculationDisponible(immatriculation, null);

        Vehicule vehicule = new Vehicule();
        vehicule.decrire(immatriculation, cmd.marque(), cmd.modele(), cmd.capacite(), cmd.kilometrage());
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return repository.save(vehicule);
    }

    @Transactional
    public Vehicule modifier(Long id, VehiculeCommand cmd) {
        Vehicule vehicule = charger(id);
        String immatriculation = normaliser(cmd.immatriculation());
        verifierImmatriculationDisponible(immatriculation, id);

        vehicule.decrire(immatriculation, cmd.marque(), cmd.modele(), cmd.capacite(), cmd.kilometrage());
        return repository.save(vehicule);
    }

    @Transactional
    public Vehicule changerStatut(Long id, StatutVehicule statut) {
        Vehicule vehicule = charger(id);
        vehicule.setStatut(statut);
        return repository.save(vehicule);
    }

    /** Échoue (409) si le véhicule est référencé par une mission. */
    @Transactional
    public void supprimer(Long id) {
        charger(id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Vehicule trouver(Long id) {
        return charger(id);
    }

    @Transactional(readOnly = true)
    public List<Vehicule> lister() {
        return repository.findAll();
    }

    /** Utilisé par le module mission avant une affectation. */
    @Transactional(readOnly = true)
    public void verifierUtilisable(Long vehiculeId) {
        if (!charger(vehiculeId).estUtilisable()) {
            throw new BusinessException("Le véhicule " + vehiculeId + " n'est pas utilisable");
        }
    }

    private Vehicule charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Véhicule introuvable : " + id));
    }

    private void verifierImmatriculationDisponible(String immatriculation, Long idExclu) {
        if (repository.existsByImmatriculation(immatriculation, idExclu)) {
            throw new ConflictException("Un véhicule avec cette immatriculation existe déjà");
        }
    }

    private static String normaliser(String immatriculation) {
        return immatriculation.trim().toUpperCase(Locale.ROOT);
    }
}
