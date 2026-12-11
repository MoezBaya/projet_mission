package com.example.projet_mission.identity.domain.port;

public interface PasswordHasher {

    String hash(String motDePasseClair);

    boolean matches(String motDePasseClair, String motDePasseHache);


    String hashFactice();

    boolean needsUpgrade(String hash);
}
