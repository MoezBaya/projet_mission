package com.example.projet_mission.shared.domain.exception;

/** Jeton absent, invalide, expire ou revoque (HTTP 401). */
public class JetonInvalideException extends RuntimeException {
    public JetonInvalideException(String message) {
        super(message);
    }
}
