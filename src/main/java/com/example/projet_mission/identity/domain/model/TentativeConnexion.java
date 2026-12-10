package com.example.projet_mission.identity.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Compteur d'echecs de connexion et verrouillage temporaire.
 */
@Getter
@Setter
public class TentativeConnexion {

    private Long id;
    private PorteeTentative portee;
    private String cle;
    private String adresseIp;
    private int nombreEchecs;
    private LocalDateTime derniereTentativeLe;
    private LocalDateTime verrouilleJusqua;

    public static TentativeConnexion creer(PorteeTentative portee, String cle, String adresseIp) {
        TentativeConnexion tentative = new TentativeConnexion();
        tentative.portee = portee;
        tentative.cle = cle;
        tentative.adresseIp = adresseIp;
        tentative.nombreEchecs = 0;
        return tentative;
    }

    public void enregistrerEchec(int maximum, Duration dureeVerrouillage, LocalDateTime maintenant) {
        this.nombreEchecs = this.nombreEchecs + 1;
        this.derniereTentativeLe = maintenant;
        if (this.nombreEchecs >= maximum) {
            this.verrouilleJusqua = maintenant.plus(dureeVerrouillage);
        }
    }

    public boolean estVerrouille(LocalDateTime maintenant) {
        return verrouilleJusqua != null && verrouilleJusqua.isAfter(maintenant);
    }

    public void reinitialiser() {
        this.nombreEchecs = 0;
        this.verrouilleJusqua = null;
        this.derniereTentativeLe = null;
    }
}
