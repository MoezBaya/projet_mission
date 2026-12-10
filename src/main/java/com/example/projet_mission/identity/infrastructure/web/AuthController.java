package com.example.projet_mission.identity.infrastructure.web;

import com.example.projet_mission.identity.application.AuthService;
import com.example.projet_mission.identity.infrastructure.web.dto.LoginRequest;
import com.example.projet_mission.identity.infrastructure.web.dto.LoginResponse;
import com.example.projet_mission.identity.infrastructure.web.dto.LogoutRequest;
import com.example.projet_mission.identity.infrastructure.web.dto.RefreshRequest;
import com.example.projet_mission.shared.web.AdresseIpClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/api")
public class AuthController {

    private final AuthService authService;
    private final AdresseIpClient adresseIpClient;

    public AuthController(AuthService authService, AdresseIpClient adresseIpClient) {
        this.authService = authService;
        this.adresseIpClient = adresseIpClient;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return LoginResponse.from(
                authService.login(request.toCommand(), adresseIpClient.extraire(servletRequest)));
    }

    /**
     * Rotation du jeton de rafraichissement. Le jeton fourni est invalide et
     * remplace par un nouveau couple de jetons.
     */
    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshRequest request, HttpServletRequest servletRequest) {
        return LoginResponse.from(
                authService.rafraichir(request.refreshToken(), adresseIpClient.extraire(servletRequest)));
    }

    /**
     * Deconnexion : revoque la famille de jetons du refresh token fourni.
     * L'access token reste valable au plus 15 minutes ; le client doit le supprimer.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody(required = false) LogoutRequest request, HttpServletRequest servletRequest) {
        authService.deconnexion(request != null ? request.refreshToken() : null,
                adresseIpClient.extraire(servletRequest));
    }

    /** Deconnexion sur tous les appareils : revoque tous les refresh tokens du compte. */
    @PostMapping("/logout-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logoutAll(Authentication authentication, HttpServletRequest servletRequest) {
        authService.deconnexionPartout(authentication.getName(), adresseIpClient.extraire(servletRequest));
    }
}
