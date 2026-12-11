package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.LoginCommand;
import com.example.projet_mission.identity.application.command.LoginResult;
import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.model.JetonEmis;
import com.example.projet_mission.identity.domain.model.RefreshToken;
import com.example.projet_mission.identity.domain.model.SessionTokens;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import com.example.projet_mission.identity.domain.port.TokenIssuer;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.domain.exception.JetonInvalideException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import com.example.projet_mission.shared.domain.exception.UnauthorizedException;
import com.example.projet_mission.shared.security.HacheurJeton;
import com.example.projet_mission.shared.security.JwtService;
import com.example.projet_mission.shared.security.SecurityAuditLogger;
import com.example.projet_mission.shared.security.TokenType;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final String IDENTIFIANTS_INVALIDES = "Email ou mot de passe incorrect";

    private final UtilisateurRepository repository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BruteForceService bruteForceService;
    private final JwtService jwtService;
    private final SecurityAuditLogger audit;
    private final Clock clock;

    public AuthService(UtilisateurRepository repository,
                       PasswordHasher passwordHasher,
                       TokenIssuer tokenIssuer,
                       RefreshTokenRepository refreshTokenRepository,
                       BruteForceService bruteForceService,
                       JwtService jwtService,
                       SecurityAuditLogger audit,
                       Clock clock) {
        this.repository = repository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.refreshTokenRepository = refreshTokenRepository;
        this.bruteForceService = bruteForceService;
        this.jwtService = jwtService;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    public LoginResult login(LoginCommand cmd, String adresseIp) {
        String email = normaliser(cmd.email());
        LocalDateTime maintenant = LocalDateTime.now(clock);

        bruteForceService.verifierAdresseIp(adresseIp, maintenant);

        IdentifiantsCompte identifiants = repository.findIdentifiantsParEmail(email).orElse(null);
        boolean compteVerrouille = identifiants != null
                && bruteForceService.estCompteVerrouille(email, maintenant);

        boolean verifiable = identifiants != null && !compteVerrouille;
        String hash = verifiable ? identifiants.hashMotDePasse() : passwordHasher.hashFactice();
        boolean motDePasseCorrect = passwordHasher.matches(cmd.motDePasse(), hash);

        if (!verifiable || !motDePasseCorrect) {

            bruteForceService.enregistrerEchec(email, adresseIp, verifiable, maintenant);
            audit.evenement("LOGIN", email, adresseIp, compteVerrouille ? "COMPTE_VERROUILLE" : "ECHEC");
            throw new UnauthorizedException(IDENTIFIANTS_INVALIDES);
        }

        Utilisateur utilisateur = repository.findById(identifiants.utilisateurId())
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + identifiants.utilisateurId()));

        if (passwordHasher.needsUpgrade(hash)) {
            repository.save(utilisateur, passwordHasher.hash(cmd.motDePasse()));
        }

        bruteForceService.reinitialiserCompte(email, maintenant);
        PaireEmise paire = emettre(utilisateur, UUID.randomUUID().toString());
        audit.evenement("LOGIN", email, adresseIp, "SUCCES");
        return new LoginResult(paire.tokens(), utilisateur);
    }

    @Transactional
    public SessionTokens rafraichir(String refreshToken, String adresseIp) {
        LocalDateTime maintenant = LocalDateTime.now(clock);

        Claims claims = jwtService.parse(refreshToken, TokenType.REFRESH)
                .orElseThrow(() -> new JetonInvalideException("Jeton de rafraichissement invalide"));

        String jti = claims.getId();
        String sujet = claims.getSubject();

        RefreshToken stocke = refreshTokenRepository.findByJtiPourMiseAJour(jti)
                .orElseThrow(() -> new JetonInvalideException("Jeton de rafraichissement invalide"));

        if (!stocke.getHashJeton().equals(HacheurJeton.sha256(refreshToken))) {
            throw new JetonInvalideException("Jeton de rafraichissement invalide");
        }

        if (stocke.estRejoue()) {
            refreshTokenRepository.revoquerFamille(stocke.getFamilleId(), maintenant);
            audit.evenement("REFRESH", sujet, adresseIp, "REJEU_DETECTE");
            throw new JetonInvalideException("Jeton de rafraichissement invalide");
        }
        if (stocke.estRevoque() || stocke.estExpire(maintenant)) {
            audit.evenement("REFRESH", sujet, adresseIp, "JETON_REVOQUE");
            throw new JetonInvalideException("Jeton de rafraichissement invalide");
        }

        Utilisateur utilisateur = repository.findById(stocke.getUtilisateurId())
                .orElseThrow(() -> new JetonInvalideException("Jeton de rafraichissement invalide"));

        PaireEmise paire = emettre(utilisateur, stocke.getFamilleId());
        stocke.marquerUtilise(paire.refreshJti(), maintenant);
        refreshTokenRepository.save(stocke);

        audit.evenement("REFRESH", sujet, adresseIp, "SUCCES");
        return paire.tokens();
    }

    @Transactional
    public void deconnexion(String refreshToken, String adresseIp) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            jwtService.parse(refreshToken, TokenType.REFRESH)
                    .map(Claims::getId)
                    .flatMap(refreshTokenRepository::findByJti)
                    .ifPresent(stocke -> refreshTokenRepository.revoquerFamille(
                            stocke.getFamilleId(), LocalDateTime.now(clock)));
        }
        audit.evenement("LOGOUT", null, adresseIp, "SUCCES");
    }

    @Transactional
    public void deconnexionPartout(String email, String adresseIp) {
        IdentifiantsCompte identifiants = repository.findIdentifiantsParEmail(normaliser(email)).orElse(null);
        if (identifiants != null) {
            refreshTokenRepository.revoquerTous(identifiants.utilisateurId(), LocalDateTime.now(clock));
        }
        audit.evenement("LOGOUT_ALL", email, adresseIp, "SUCCES");
    }

    private PaireEmise emettre(Utilisateur utilisateur, String familleId) {
        JetonEmis access = tokenIssuer.emettreAccessToken(utilisateur);
        JetonEmis refresh = tokenIssuer.emettreRefreshToken(utilisateur);

        LocalDateTime expireLe = LocalDateTime.ofInstant(refresh.expireLe(), clock.getZone());
        refreshTokenRepository.save(RefreshToken.creer(
                utilisateur.getId(),
                refresh.jti(),
                HacheurJeton.sha256(refresh.jeton()),
                familleId,
                expireLe));

        SessionTokens tokens = SessionTokens.of(
                access.jeton(), refresh.jeton(), access.expireLe(), refresh.expireLe(), clock);
        return new PaireEmise(tokens, refresh.jti());
    }

    private static String normaliser(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private record PaireEmise(SessionTokens tokens, String refreshJti) {
    }
}
