package com.example.projet_mission.shared.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Trace les evenements de securite (connexion, echec, verrouillage, rafraichissement).
 * Aucun mot de passe ni jeton n'est journalise : seuls l'email, l'IP et le resultat.
 */
@Component
public class SecurityAuditLogger {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuditLogger.class);

    public void evenement(String type, String email, String ip, String resultat) {
        log.info("SECURITY event={} email={} ip={} result={}", type, email, ip, resultat);
    }
}
