package com.example.projet_mission.shared.domain.exception;

/** Conflit avec l'état actuel des données : doublon, chevauchement... (HTTP 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
