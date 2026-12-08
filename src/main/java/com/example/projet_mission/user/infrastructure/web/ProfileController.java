package com.example.projet_mission.user.infrastructure.web;

import com.example.projet_mission.user.application.PasswordService;

import com.example.projet_mission.user.application.ProfileService;
import com.example.projet_mission.user.infrastructure.web.dto.ChangerPasswordRequest;
import com.example.projet_mission.user.infrastructure.web.dto.UtilisateurProfileResponse;
import com.example.projet_mission.user.infrastructure.web.dto.UtilisateurRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/profile")
public class ProfileController {

    private final ProfileService profileService;
    private final PasswordService passwordService;

    public ProfileController(ProfileService profileService, PasswordService passwordService) {
        this.profileService = profileService;
        this.passwordService = passwordService;
    }

    @GetMapping
    public UtilisateurProfileResponse voirProfile(Authentication authentication) {
        return profileService.voirProfile(authentication.getName());
    }

    @PutMapping
    public UtilisateurProfileResponse modifierProfile(Authentication authentication,
                                                      @RequestBody UtilisateurRequest request) {
        return profileService.modifierProfile(authentication.getName(), request);
    }

    @PutMapping("/password")
    public void changerPassword(Authentication authentication,
                                @RequestBody ChangerPasswordRequest request) {
        passwordService.changerPassword(authentication.getName(), request);
    }
}
