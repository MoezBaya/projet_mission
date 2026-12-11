package com.example.projet_mission.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * Determine l'adresse IP du client, utilisee pour la limitation des tentatives
 * de connexion.
 *
 * <p>L'en-tete {@code X-Forwarded-For} n'est volontairement jamais lu ici : il est
 * fourni par le client et donc falsifiable. Un attaquant qui le change a chaque
 * requete contournerait le verrouillage par IP, ou ferait bloquer l'adresse d'un
 * tiers.
 *
 * <p>Derriere un reverse proxy, c'est Tomcat qui reecrit {@code getRemoteAddr()}
 * a partir de {@code X-Forwarded-For}, et uniquement si la requete vient d'un proxy
 * declare de confiance. Cela s'active avec {@code server.forward-headers-strategy=native}
 * et {@code server.tomcat.remoteip.internal-proxies} (voir application.properties).
 */
@Component
public class AdresseIpClient {

    static final String INCONNUE = "inconnue";

    public String extraire(HttpServletRequest request) {
        if (request == null) {
            return INCONNUE;
        }
        String remote = request.getRemoteAddr();
        return (remote == null || remote.isBlank()) ? INCONNUE : remote;
    }
}
