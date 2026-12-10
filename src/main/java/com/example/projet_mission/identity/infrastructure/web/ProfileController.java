package com.example.projet_mission.identity.infrastructure.web;

import com.example.projet_mission.identity.application.PasswordService;
import com.example.projet_mission.identity.application.ProfileService;
import com.example.projet_mission.identity.infrastructure.web.dto.ChangePasswordRequest;
import com.example.projet_mission.identity.infrastructure.web.dto.ProfileResponse;
import com.example.projet_mission.identity.infrastructure.web.dto.ProfileUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
    public ProfileResponse voir(Authentication authentication) {
        return ProfileResponse.from(profileService.voir(authentication.getName()));
    }

    @PutMapping
    public ProfileResponse modifier(Authentication authentication, @Valid @RequestBody ProfileUpdateRequest request) {
        return ProfileResponse.from(profileService.modifier(authentication.getName(), request.toCommand()));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        passwordService.changer(authentication.getName(), request.toCommand());
    }
}
