package com.example.projet_mission.shared.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdresseIpClientTest {

    private final AdresseIpClient client = new AdresseIpClient();

    @Test
    @DisplayName("l'adresse retenue est celle de la connexion")
    void utiliseAdresseDeLaConnexion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.7");

        assertEquals("203.0.113.7", client.extraire(request));
    }

    @Test
    @DisplayName("X-Forwarded-For fourni par le client est ignore : il est falsifiable")
    void ignoreXForwardedForFalsifie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.7");
        request.addHeader("X-Forwarded-For", "1.2.3.4");

        assertEquals("203.0.113.7", client.extraire(request));
    }

    @Test
    @DisplayName("requete absente ou sans adresse : valeur neutre, jamais d'exception")
    void valeurNeutre() {
        assertEquals(AdresseIpClient.INCONNUE, client.extraire(null));

        MockHttpServletRequest sansAdresse = new MockHttpServletRequest();
        sansAdresse.setRemoteAddr("");
        assertEquals(AdresseIpClient.INCONNUE, client.extraire(sansAdresse));
    }
}
