package com.example.projet_mission.identity.domain.model;

/**
 * Portee du comptage des tentatives de connexion : par compte (email) ou par
 * adresse IP. Une seule table couvre les deux, avec une cle unique par portee.
 */
public enum PorteeTentative {
    COMPTE,
    ADRESSE_IP
}
