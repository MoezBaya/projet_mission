package com.example.projet_mission.shared.domain.exception;

/** Limite de tentatives de connexion depassee (HTTP 429). */
public class TropDeTentativesException extends RuntimeException {
    public TropDeTentativesException(String message) {
        super(message);
    }
}
