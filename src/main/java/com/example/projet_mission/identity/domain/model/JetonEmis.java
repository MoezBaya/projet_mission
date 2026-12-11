package com.example.projet_mission.identity.domain.model;

import java.time.Instant;

public record JetonEmis(String jeton, String jti, Instant expireLe) {
}
