package com.example.projet_mission.vehicule.infrastructure.persistence;

import com.example.projet_mission.vehicule.domain.model.Vehicule;
import org.springframework.stereotype.Component;

@Component
public class VehiculeMapper {

    public VehiculeJpaEntity toEntity(Vehicule v) {
        VehiculeJpaEntity e = new VehiculeJpaEntity();
        e.setId(v.getId());
        e.setImmatriculation(v.getImmatriculation());
        e.setMarque(v.getMarque());
        e.setModele(v.getModele());
        e.setCapacite(v.getCapacite());
        e.setKilometrage(v.getKilometrage());
        e.setStatut(v.getStatut());
        return e;
    }

    public Vehicule toDomain(VehiculeJpaEntity e) {
        Vehicule v = new Vehicule();
        v.setId(e.getId());
        v.decrire(e.getImmatriculation(), e.getMarque(), e.getModele(), e.getCapacite(), e.getKilometrage());
        v.setStatut(e.getStatut());
        return v;
    }
}
