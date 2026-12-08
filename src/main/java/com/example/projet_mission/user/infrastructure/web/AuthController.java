package com.example.projet_mission.user.infrastructure.web;

import com.example.projet_mission.user.application.AuthentificationService;
import com.example.projet_mission.user.infrastructure.web.dto.LoginRequest;
import com.example.projet_mission.user.infrastructure.web.dto.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api")
public class AuthController {

    private final AuthentificationService authService;

    public AuthController(AuthentificationService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        authService.logout();
        return ResponseEntity.noContent().build();
    }
}
