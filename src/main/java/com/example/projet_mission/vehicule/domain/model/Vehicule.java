package com.example.projet_mission.vehicule.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Vehicule {

    private Long id;
    private String immatriculation;
    private String marque;
    private String modele;
    private int capacite;
    private long kilometrage;
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    /** Un véhicule peut être affecté à une mission uniquement s'il est en état de rouler. */
    public boolean estUtilisable() {
        return statut == StatutVehicule.DISPONIBLE;
    }

    public void decrire(String immatriculation, String marque, String modele, int capacite, long kilometrage) {
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.capacite = capacite;
        this.kilometrage = kilometrage;
    }
}
