package com.example.projet_mission.shared.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class HacheurJetonTest {

    @Test
    @DisplayName("le meme jeton donne toujours le meme hash")
    void hashDeterministe() {
        assertEquals(HacheurJeton.sha256("abc"), HacheurJeton.sha256("abc"));
    }

    @Test
    @DisplayName("deux jetons differents donnent des hash differents")
    void hashDifferents() {
        assertNotEquals(HacheurJeton.sha256("abc"), HacheurJeton.sha256("abd"));
    }

    @Test
    @DisplayName("le hash fait 64 caracteres hexadecimaux (SHA-256)")
    void longueurHash() {
        String hash = HacheurJeton.sha256("abc");
        assertEquals(64, hash.length());
        assertEquals(true, hash.matches("[0-9a-f]{64}"));
    }
}
