package com.example.projet_mission.identity.domain.model;

import java.time.Instant;

/**
 * Jeton emis par l'infrastructure, avec son identifiant unique (jti) et sa date
 * d'expiration : l'application a besoin des trois pour persister et revocer.
 */
public record JetonEmis(String jeton, String jti, Instant expireLe) {
}
