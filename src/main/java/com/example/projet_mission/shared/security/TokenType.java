package com.example.projet_mission.shared.security;

/**
 * Type de jeton porte par la claim "typ". Un jeton d'acces est refuse par le filtre
 * d'authentification et un jeton de rafraichissement est refuse par la rotation.
 */
public enum TokenType {
    ACCESS,
    REFRESH
}
