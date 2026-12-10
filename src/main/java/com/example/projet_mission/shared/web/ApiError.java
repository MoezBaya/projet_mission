package com.example.projet_mission.shared.web;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

/** Corps JSON uniforme renvoyé pour toutes les erreurs de l'API. */
public record ApiError(Instant timestamp, int status, String error, String message, List<String> details) {

    public static ApiError of(HttpStatus status, String message) {
        return of(status, message, List.of());
    }

    public static ApiError of(HttpStatus status, String message, List<String> details) {
        return new ApiError(Instant.now(), status.value(), status.name(), message, details);
    }
}
