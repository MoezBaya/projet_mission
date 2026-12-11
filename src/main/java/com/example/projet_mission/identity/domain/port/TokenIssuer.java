package com.example.projet_mission.identity.domain.port;

import com.example.projet_mission.identity.domain.model.JetonEmis;
import com.example.projet_mission.identity.domain.model.Utilisateur;

public interface TokenIssuer {

    JetonEmis emettreAccessToken(Utilisateur utilisateur);

    JetonEmis emettreRefreshToken(Utilisateur utilisateur);
}
