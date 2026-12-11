package com.example.projet_mission.shared.security;

import com.example.projet_mission.shared.config.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    /** 32 octets encodes en Base64 : longueur minimale imposee par HS256. */
    private static final String CLE = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties(
                CLE, "projet_mission", Duration.ofMinutes(15), Duration.ofDays(7), Duration.ofSeconds(30));
        jwtService = new JwtService(properties);
    }

    @Test
    @DisplayName("un secret trop court est refuse au demarrage")
    void refuseSecretTropCourt() {
        JwtProperties properties = new JwtProperties(
                "c2hvcnQ=", "projet_mission", Duration.ofMinutes(15), Duration.ofDays(7), null);
        assertThrows(IllegalStateException.class, () -> new JwtService(properties));
    }

    @Test
    @DisplayName("un jeton d'acces valide est accepte et porte le bon sujet")
    void valideJetonAcces() {
        String jti = jwtService.nouveauJti();
        String jeton = jwtService.genererAccessToken("moez@exemple.tn", "DIRECTEUR", jti);

        assertTrue(jwtService.extraireSujetSiValide(jeton).isPresent());
        assertEquals("moez@exemple.tn", jwtService.extraireSujetSiValide(jeton).orElseThrow());
        assertNotNull(jti);
    }

    @Test
    @DisplayName("un jeton de rafraichissement n'est PAS accepte comme jeton d'acces")
    void refuseJetonRefreshCommeAcces() {
        String jeton = jwtService.genererRefreshToken("moez@exemple.tn", jwtService.nouveauJti());
        assertFalse(jwtService.extraireSujetSiValide(jeton).isPresent());
    }

    @Test
    @DisplayName("un jeton d'acces n'est PAS accepte comme jeton de rafraichissement")
    void refuseJetonAccesCommeRefresh() {
        String jeton = jwtService.genererAccessToken("moez@exemple.tn", "DIRECTEUR", jwtService.nouveauJti());
        assertFalse(jwtService.parse(jeton, TokenType.REFRESH).isPresent());
    }

    @Test
    @DisplayName("un jeton signe avec une autre cle est rejete")
    void refuseJetonAvecAutreCle() {
        JwtProperties autres = new JwtProperties(
                "QUJDREVGR0hJSktMTU5PUFFSU1RVVldYWVphYmNkZWY=", "projet_mission",
                Duration.ofMinutes(15), Duration.ofDays(7), null);
        JwtService autreService = new JwtService(autres);
        String jeton = autreService.genererAccessToken("moez@exemple.tn", "DIRECTEUR", "x");

        assertFalse(jwtService.extraireSujetSiValide(jeton).isPresent());
    }

    @Test
    @DisplayName("un jeton corrompu est rejete sans exception")
    void refuseJetonCorrompu() {
        Optional<String> sujet = jwtService.extraireSujetSiValide("pas.un.jeton");
        assertFalse(sujet.isPresent());
    }
}
