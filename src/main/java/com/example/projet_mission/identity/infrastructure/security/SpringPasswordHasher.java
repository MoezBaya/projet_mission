package com.example.projet_mission.identity.infrastructure.security;

import com.example.projet_mission.identity.domain.port.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpringPasswordHasher implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    public SpringPasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String hash(String motDePasseClair) {
        return passwordEncoder.encode(motDePasseClair);
    }

    @Override
    public boolean matches(String motDePasseClair, String motDePasseHache) {
        return passwordEncoder.matches(motDePasseClair, motDePasseHache);
    }
}
