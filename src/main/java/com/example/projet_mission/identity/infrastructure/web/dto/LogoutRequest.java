package com.example.projet_mission.identity.infrastructure.web.dto;

/**
 * Corps de la requete de deconnexion. Le refresh token est facultatif : la
 * deconnexion reste idempotente meme si le client l'a deja oublie.
 */
public record LogoutRequest(String refreshToken) {
}
