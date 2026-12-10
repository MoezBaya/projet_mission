package com.example.projet_mission.shared.domain.exception;

/** Règle métier violée (HTTP 400). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
