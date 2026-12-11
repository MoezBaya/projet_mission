package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import com.example.projet_mission.shared.config.SecurityProperties;
import com.example.projet_mission.shared.domain.exception.TropDeTentativesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BruteForceServiceTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 10, 10, 0);

    private Map<String, TentativeConnexion> store;
    private boolean echouerAuProchainSave;
    private BruteForceService service;

    /** Faux depot en memoire : le port est une interface, aucun Spring requis. */
    private final TentativeConnexionRepository repository = new TentativeConnexionRepository() {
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
            if (echouerAuProchainSave) {
                echouerAuProchainSave = false;
                throw new DataIntegrityViolationException("doublon sur uk_tentative_portee_cle");
            }
            store.put(tentative.getPortee().name() + ":" + tentative.getCle(), tentative);
            return tentative;
        }

        @Override
        public void purgerExpires(LocalDateTime limite) {
            store.entrySet().removeIf(e -> e.getValue().getVerrouilleJusqua() != null
                    && e.getValue().getVerrouilleJusqua().isBefore(limite));
        }
    };

    @BeforeEach
    void setUp() {
        store = new HashMap<>();
        SecurityProperties properties = new SecurityProperties(
                3, Duration.ofMinutes(15), 10, Duration.ofHours(1), 12, 12);
        echouerAuProchainSave = false;
        service = new BruteForceService(repository, properties, new TransactionManagerSansEffet());
    }

    @Test
    @DisplayName("le compte se verrouille apres le nombre maximal d'echecs")
    void verrouilleCompteApresEchecs() {
        for (int i = 0; i < 3; i++) {
            service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", true, MAINTENANT);
        }
        assertTrue(service.estCompteVerrouille("moez@exemple.tn", MAINTENANT));
    }

    @Test
    @DisplayName("un compte existant n'est pas verrouille avant le seuil")
    void neVerrouillePasAvantSeuil() {
        service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", true, MAINTENANT);
        service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", true, MAINTENANT);
        assertFalse(service.estCompteVerrouille("moez@exemple.tn", MAINTENANT));
    }

    @Test
    @DisplayName("un compte inexistant ne genere aucun compteur par compte")
    void neComptePasUnCompteInexistant() {
        service.enregistrerEchec("fantome@exemple.tn", "10.0.0.1", false, MAINTENANT);
        assertFalse(service.estCompteVerrouille("fantome@exemple.tn", MAINTENANT));
    }

    @Test
    @DisplayName("l'adresse IP est verrouillee apres trop d'echecs, compte inexistant compris")
    void verrouilleAdresseIp() {
        for (int i = 0; i < 10; i++) {
            service.enregistrerEchec("fantome" + i + "@exemple.tn", "10.0.0.1", false, MAINTENANT);
        }
        assertThrows(TropDeTentativesException.class,
                () -> service.verifierAdresseIp("10.0.0.1", MAINTENANT));
    }

    @Test
    @DisplayName("une connexion reussie leve le verrouillage du compte")
    void reinitialiseCompteApresSucces() {
        for (int i = 0; i < 3; i++) {
            service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", true, MAINTENANT);
        }
        assertTrue(service.estCompteVerrouille("moez@exemple.tn", MAINTENANT));

        service.reinitialiserCompte("moez@exemple.tn", MAINTENANT);
        assertFalse(service.estCompteVerrouille("moez@exemple.tn", MAINTENANT));
    }

    @Test
    @DisplayName("une connexion reussie ne releve PAS le verrouillage par IP")
    void neReinitialisePasLeVerrouillageIp() {
        for (int i = 0; i < 10; i++) {
            service.enregistrerEchec("fantome" + i + "@exemple.tn", "10.0.0.1", false, MAINTENANT);
        }
        service.reinitialiserCompte("moez@exemple.tn", MAINTENANT);
        assertThrows(TropDeTentativesException.class,
                () -> service.verifierAdresseIp("10.0.0.1", MAINTENANT));
    }

    @Test
    @DisplayName("si deux requetes creent le compteur en meme temps, l'echec est rejoue et compte une seule fois")
    void rejoueApresCreationConcurrente() {
        echouerAuProchainSave = true;

        service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", true, MAINTENANT);

        assertEquals(1, store.get("COMPTE:moez@exemple.tn").getNombreEchecs());
        assertEquals(1, store.get("ADRESSE_IP:10.0.0.1").getNombreEchecs());
    }

    @Test
    @DisplayName("un echec pendant un verrouillage compte l'IP mais ne touche pas au compteur du compte")
    void neComptabilisePasLeCompteQuandIlEstExclu() {
        service.enregistrerEchec("moez@exemple.tn", "10.0.0.1", false, MAINTENANT);

        assertFalse(store.containsKey("COMPTE:moez@exemple.tn"));
        assertEquals(1, store.get("ADRESSE_IP:10.0.0.1").getNombreEchecs());
    }

    /** Les doublures en memoire n'ont pas besoin de transactions. */
    private static class TransactionManagerSansEffet implements PlatformTransactionManager {
        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
        }

        @Override
        public void rollback(TransactionStatus status) {
        }
    }
}
