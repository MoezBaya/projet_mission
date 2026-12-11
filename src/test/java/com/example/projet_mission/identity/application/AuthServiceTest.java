package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.application.command.LoginCommand;
import com.example.projet_mission.identity.application.command.LoginResult;
import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.model.JetonEmis;
import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.RefreshToken;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.SessionTokens;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.PasswordHasher;
import com.example.projet_mission.identity.domain.port.RefreshTokenRepository;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import com.example.projet_mission.identity.domain.port.TokenIssuer;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.config.JwtProperties;
import com.example.projet_mission.shared.config.SecurityProperties;
import com.example.projet_mission.shared.domain.exception.JetonInvalideException;
import com.example.projet_mission.shared.domain.exception.UnauthorizedException;
import com.example.projet_mission.shared.security.JwtService;
import com.example.projet_mission.shared.security.SecurityAuditLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du coeur de l'authentification.
 *
 * Les ports sont des interfaces : on les remplace par des doublures en memoire,
 * sans demarrer Spring ni base de donnees. C'est exactement ce que l'architecture
 * hexagonale rend possible.
 */
class AuthServiceTest {

    private static final String CLE = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 10, 10, 0);
    private static final Instant MAINTENANT_INSTANT = MAINTENANT.atZone(ZoneId.systemDefault()).toInstant();

    private FauxUtilisateurRepository utilisateurs;
    private FauxRefreshTokenRepository jetons;
    private FauxTentativeRepository tentatives;
    private FauxHasher hasher;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        utilisateurs = new FauxUtilisateurRepository();
        jetons = new FauxRefreshTokenRepository();
        tentatives = new FauxTentativeRepository();
        hasher = new FauxHasher();

        JwtService jwtService = new JwtService(new JwtProperties(
                CLE, "projet_mission", Duration.ofMinutes(15), Duration.ofDays(7), Duration.ofSeconds(30)));
        SecurityProperties properties = new SecurityProperties(
                3, Duration.ofMinutes(15), 10, Duration.ofHours(1), 12, 12);

        authService = new AuthService(
                utilisateurs,
                hasher,
                new FauxTokenIssuer(jwtService),
                jetons,
                new BruteForceService(tentatives, properties, new FauxTransactionManager()),
                jwtService,
                new SecurityAuditLogger(),
                Clock.fixed(MAINTENANT_INSTANT, ZoneId.systemDefault()));
    }

    @Test
    @DisplayName("une connexion reussie renvoie un access token et un refresh token")
    void connexionReussie() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");

        LoginResult resultat = authService.login(
                new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        assertNotNull(resultat.tokens().accessToken());
        assertNotNull(resultat.tokens().refreshToken());
        assertEquals("moez@exemple.tn", resultat.utilisateur().getEmail());
        assertTrue(jetons.store.size() == 1, "le refresh token doit etre persiste");
    }

    @Test
    @DisplayName("un mauvais mot de passe est refuse avec un message identique")
    void mauvaisMotDePasseRefuse() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");

        UnauthorizedException e = assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("moez@exemple.tn", "MauvaisMotDePasse1!"), "10.0.0.1"));

        assertEquals("Email ou mot de passe incorrect", e.getMessage());
    }

    @Test
    @DisplayName("un email inexistant donne exactement le meme message qu'un mauvais mot de passe")
    void emailInexistantMemeMessage() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");

        UnauthorizedException e = assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("fantome@exemple.tn", "MauvaisMotDePasse1!"), "10.0.0.1"));

        assertEquals("Email ou mot de passe incorrect", e.getMessage());
    }

    @Test
    @DisplayName("pour un email inexistant, le hash factice est utilise : le cout de verification est constant")
    void utiliseLeHashFacticePourUnEmailInexistant() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");

        assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("fantome@exemple.tn", "peu-importe"), "10.0.0.1"));

        assertEquals(hasher.hashFactice(), hasher.dernierHashVerifie,
                "un email inexistant doit etre verifie contre le hash factice");
    }

    @Test
    @DisplayName("apres trop d'echecs, le bon mot de passe est refuse avec le meme message qu'un mauvais")
    void verrouilleLeCompteApresEchecs() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");

        UnauthorizedException echecOrdinaire = assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("moez@exemple.tn", "Mauvais1!"), "10.0.0.1"));
        for (int i = 0; i < 2; i++) {
            assertThrows(UnauthorizedException.class, () -> authService.login(
                    new LoginCommand("moez@exemple.tn", "Mauvais1!"), "10.0.0.1"));
        }

        // Le compte est maintenant verrouille : meme le bon mot de passe est refuse...
        UnauthorizedException verrouille = assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1"));
        // ... avec exactement le meme message : rien ne revele que le compte existe.
        assertEquals(echecOrdinaire.getMessage(), verrouille.getMessage());
        // ... et avec le meme cout de verification (hash factice).
        assertEquals(hasher.hashFactice(), hasher.dernierHashVerifie);
    }

    @Test
    @DisplayName("un compte verrouille n'est pas prolonge par de nouvelles tentatives")
    void leVerrouillageNEstPasProlonge() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        for (int i = 0; i < 3; i++) {
            assertThrows(UnauthorizedException.class, () -> authService.login(
                    new LoginCommand("moez@exemple.tn", "Mauvais1!"), "10.0.0.1"));
        }
        LocalDateTime finInitiale = tentatives.store.get("COMPTE:moez@exemple.tn").getVerrouilleJusqua();
        int echecsInitiaux = tentatives.store.get("COMPTE:moez@exemple.tn").getNombreEchecs();

        assertThrows(UnauthorizedException.class, () -> authService.login(
                new LoginCommand("moez@exemple.tn", "Mauvais1!"), "10.0.0.1"));

        assertEquals(finInitiale, tentatives.store.get("COMPTE:moez@exemple.tn").getVerrouilleJusqua());
        assertEquals(echecsInitiaux, tentatives.store.get("COMPTE:moez@exemple.tn").getNombreEchecs());
        // L'adresse IP, elle, continue d'etre comptee.
        assertEquals(4, tentatives.store.get("ADRESSE_IP:10.0.0.1").getNombreEchecs());
    }

    @Test
    @DisplayName("la rotation invalide le refresh token consomme")
    void rotationInvalideLAncienJeton() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        LoginResult connexion = authService.login(new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        SessionTokens renouvele = authService.rafraichir(connexion.tokens().refreshToken(), "10.0.0.1");

        assertNotNull(renouvele.refreshToken());
        assertFalse(connexion.tokens().refreshToken().equals(renouvele.refreshToken()));
        assertTrue(jetons.store.values().stream().anyMatch(RefreshToken::isUtilise),
                "l'ancien jeton doit etre marque comme utilise");
    }

    @Test
    @DisplayName("rejouer un refresh token deja consomme revoque toute la famille")
    void detecteLeRejeuEtRevoqueLaFamille() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        LoginResult connexion = authService.login(new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        authService.rafraichir(connexion.tokens().refreshToken(), "10.0.0.1");

        assertThrows(JetonInvalideException.class,
                () -> authService.rafraichir(connexion.tokens().refreshToken(), "10.0.0.1"));

        assertTrue(jetons.store.values().stream().allMatch(RefreshToken::estRevoque),
                "tous les jetons de la famille doivent etre revoques apres un rejeu");
    }

    @Test
    @DisplayName("un refresh token dont le hash ne correspond pas est refuse")
    void refuseJetonDontLeHashNeCorrespondPas() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        LoginResult connexion = authService.login(new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        jetons.store.values().forEach(t -> t.setHashJeton("hash-falsifie"));

        assertThrows(JetonInvalideException.class,
                () -> authService.rafraichir(connexion.tokens().refreshToken(), "10.0.0.1"));
    }

    @Test
    @DisplayName("un access token ne peut pas servir de refresh token")
    void refuseAccessTokenCommeRefresh() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        LoginResult connexion = authService.login(new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        assertThrows(JetonInvalideException.class,
                () -> authService.rafraichir(connexion.tokens().accessToken(), "10.0.0.1"));
    }

    @Test
    @DisplayName("la deconnexion revoque la famille du refresh token")
    void deconnexionRevoqueLaFamille() {
        utilisateurs.creerUtilisateur("moez@exemple.tn", "MotDePasse1!");
        LoginResult connexion = authService.login(new LoginCommand("moez@exemple.tn", "MotDePasse1!"), "10.0.0.1");

        authService.deconnexion(connexion.tokens().refreshToken(), "10.0.0.1");

        assertThrows(JetonInvalideException.class,
                () -> authService.rafraichir(connexion.tokens().refreshToken(), "10.0.0.1"));
    }

    // ---------------------------------------------------------------- doublures

    private static class FauxHasher implements PasswordHasher {
        String dernierHashVerifie;

        @Override
        public String hash(String motDePasseClair) {
            return "h:" + motDePasseClair;
        }

        @Override
        public boolean matches(String motDePasseClair, String motDePasseHache) {
            this.dernierHashVerifie = motDePasseHache;
            return motDePasseHache != null && motDePasseHache.equals(hash(motDePasseClair));
        }

        @Override
        public String hashFactice() {
            return "h:factice";
        }

        @Override
        public boolean needsUpgrade(String hash) {
            return false;
        }
    }

    private static class FauxUtilisateurRepository implements UtilisateurRepository {
        final Map<String, IdentifiantsCompte> comptes = new HashMap<>();
        final Map<Long, Utilisateur> profils = new HashMap<>();
        Long compteur = 0L;

        void creerUtilisateur(String email, String motDePasse) {
            compteur++;
            comptes.put(email, new IdentifiantsCompte(compteur, email, "h:" + motDePasse, Role.DIRECTEUR));
            Utilisateur u = new Utilisateur();
            u.setId(compteur);
            u.setEmail(email);
            u.setRole(Role.DIRECTEUR);
            profils.put(compteur, u);
        }

        @Override
        public Utilisateur save(Utilisateur utilisateur, String hashMotDePasse) {
            return utilisateur;
        }

        @Override
        public Optional<Utilisateur> findById(Long id) {
            return Optional.ofNullable(profils.get(id));
        }

        @Override
        public Optional<Utilisateur> findByEmail(String email) {
            return comptes.values().stream()
                    .filter(c -> c.email().equals(email))
                    .findFirst()
                    .map(c -> profils.get(c.utilisateurId()));
        }

        @Override
        public Optional<IdentifiantsCompte> findIdentifiantsParEmail(String email) {
            return Optional.ofNullable(comptes.get(email));
        }

        @Override
        public List<Utilisateur> findAllByIds(Collection<Long> ids) {
            return List.of();
        }

        @Override
        public List<Utilisateur> findAllByRoleNot(Role role) {
            return List.of();
        }

        @Override
        public boolean existsByRole(Role role) {
            return false;
        }

        @Override
        public void deleteById(Long id) {
            profils.remove(id);
        }

        @Override
        public boolean existsByCin(String cin, Long idExclu) {
            return false;
        }

        @Override
        public boolean existsByEmail(String email, Long idExclu) {
            return false;
        }

        @Override
        public boolean existsByTelephone(String telephone, Long idExclu) {
            return false;
        }
    }

    private static class FauxTokenIssuer implements TokenIssuer {
        private final JwtService jwtService;

        FauxTokenIssuer(JwtService jwtService) {
            this.jwtService = jwtService;
        }

        @Override
        public JetonEmis emettreAccessToken(Utilisateur utilisateur) {
            String jti = jwtService.nouveauJti();
            return new JetonEmis(
                    jwtService.genererAccessToken(utilisateur.getEmail(), utilisateur.getRole().name(), jti),
                    jti, MAINTENANT_INSTANT.plusSeconds(900));
        }

        @Override
        public JetonEmis emettreRefreshToken(Utilisateur utilisateur) {
            String jti = jwtService.nouveauJti();
            return new JetonEmis(
                    jwtService.genererRefreshToken(utilisateur.getEmail(), jti),
                    jti, MAINTENANT_INSTANT.plusSeconds(604800));
        }
    }

    private static class FauxRefreshTokenRepository implements RefreshTokenRepository {
        final Map<String, RefreshToken> store = new HashMap<>();

        @Override
        public RefreshToken save(RefreshToken token) {
            store.put(token.getJti(), token);
            return token;
        }

        @Override
        public Optional<RefreshToken> findByJti(String jti) {
            return Optional.ofNullable(store.get(jti));
        }

        @Override
        public Optional<RefreshToken> findByJtiPourMiseAJour(String jti) {
            return findByJti(jti);
        }

        @Override
        public List<RefreshToken> findActifsParUtilisateur(Long utilisateurId) {
            return List.of();
        }

        @Override
        public void revoquerFamille(String familleId, LocalDateTime instant) {
            store.values().stream()
                    .filter(t -> t.getFamilleId().equals(familleId) && !t.estRevoque())
                    .forEach(t -> t.revoquer(instant));
        }

        @Override
        public void revoquerTous(Long utilisateurId, LocalDateTime instant) {
            store.values().stream()
                    .filter(t -> t.getUtilisateurId().equals(utilisateurId) && !t.estRevoque())
                    .forEach(t -> t.revoquer(instant));
        }

        @Override
        public void purgerExpires(LocalDateTime limite) {
            // sans objet pour les tests
        }
    }

    /** Gestionnaire de transactions sans effet : les doublures en memoire n'en ont pas besoin. */
    private static class FauxTransactionManager implements org.springframework.transaction.PlatformTransactionManager {
        @Override
        public org.springframework.transaction.TransactionStatus getTransaction(
                org.springframework.transaction.TransactionDefinition definition) {
            return new org.springframework.transaction.support.SimpleTransactionStatus();
        }

        @Override
        public void commit(org.springframework.transaction.TransactionStatus status) {
        }

        @Override
        public void rollback(org.springframework.transaction.TransactionStatus status) {
        }
    }

    private static class FauxTentativeRepository implements TentativeConnexionRepository {
        final Map<String, TentativeConnexion> store = new HashMap<>();

        @Override
        public Optional<TentativeConnexion> findByPorteeEtCle(PorteeTentative portee, String cle) {
            return Optional.ofNullable(store.get(portee.name() + ":" + cle));
        }

        @Override
        public Optional<TentativeConnexion> findByPorteeEtClePourMiseAJour(PorteeTentative portee, String cle) {
            return findByPorteeEtCle(portee, cle);
        }

        @Override
        public TentativeConnexion save(TentativeConnexion tentative) {
            store.put(tentative.getPortee().name() + ":" + tentative.getCle(), tentative);
            return tentative;
        }

        @Override
        public void purgerExpires(LocalDateTime limite) {
            // sans objet pour les tests
        }
    }
}
