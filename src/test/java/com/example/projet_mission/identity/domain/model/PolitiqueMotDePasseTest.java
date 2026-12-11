package com.example.projet_mission.identity.domain.model;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolitiqueMotDePasseTest {

    private static final int MIN = 12;

    @Test
    @DisplayName("un mot de passe conforme est accepte")
    void accepteMotDePasseSolide() {
        assertDoesNotThrow(() -> PolitiqueMotDePasse.valider(
                "Mission-2026!Fort", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }

    @Test
    @DisplayName("un mot de passe trop court est refuse")
    void refuseMotDePasseTropCourt() {
        BusinessException e = assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                "Ab1!xyz", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
        assertTrue(e.getMessage().contains("au moins"));
    }

    @Test
    @DisplayName("un mot de passe sans majuscule ni chiffre est refuse")
    void refuseMotDePasseFaible() {
        assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                "motdepassebien", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }

    @Test
    @DisplayName("la longueur maximale BCrypt (72) est respectee")
    void refuseMotDePasseTropLong() {
        String tropLong = "A1!".repeat(30);
        assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                tropLong, MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }

    @Test
    @DisplayName("un mot de passe courant est refuse")
    void refuseMotDePasseCourant() {
        assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                "Password1234!", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }

    @Test
    @DisplayName("un mot de passe contenant l'email est refuse")
    void refuseEmailDansMotDePasse() {
        assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                "Moez@Ex-2026!", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }

    @Test
    @DisplayName("un mot de passe contenant le nom est refuse")
    void refuseNomDansMotDePasse() {
        assertThrows(BusinessException.class, () -> PolitiqueMotDePasse.valider(
                "Moez-2026!Fort", MIN, "moez@exemple.tn", "Ben Baya", "Moez"));
    }
}
