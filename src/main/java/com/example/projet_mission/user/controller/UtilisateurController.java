package com.example.projet_mission.user.controller;

import com.example.projet_mission.user.dto.ChangerPasswordRequest;
import com.example.projet_mission.user.dto.UtilisateurProfileResponse;
import com.example.projet_mission.user.dto.UtilisateurRequest;
import com.example.projet_mission.user.dto.UtilisateurResponse;
import com.example.projet_mission.user.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UtilisateurRequest request) {
        try {
            UtilisateurResponse response = utilisateurService.login(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Email ou mot de passe incorrect");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        utilisateurService.logout();
        return ResponseEntity.ok().build();
    }

    @PutMapping("/modifierProfile")
    public ResponseEntity<UtilisateurProfileResponse> modifierProfile(  @RequestBody UtilisateurRequest request , Authentication authentication) {
        UtilisateurProfileResponse response = utilisateurService.modifierProfile( request , authentication) ;
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UtilisateurResponse> voirProfile(Authentication authentication) {

        UtilisateurResponse response = utilisateurService.voirProfile(authentication);
        return ResponseEntity.ok(response);
    }


    @PutMapping("/changerpassword")
    public ResponseEntity<String> changerPassword(
            @RequestBody ChangerPasswordRequest request, Authentication authentication) {

        utilisateurService.changerPassword(request, authentication);
        return ResponseEntity.ok("Mot de passe modifie avec succes");
    }

}
