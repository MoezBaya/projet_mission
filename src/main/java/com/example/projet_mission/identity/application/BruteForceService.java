package com.example.projet_mission.identity.application;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import com.example.projet_mission.identity.domain.model.TentativeConnexion;
import com.example.projet_mission.identity.domain.port.TentativeConnexionRepository;
import com.example.projet_mission.shared.config.SecurityProperties;
import com.example.projet_mission.shared.domain.exception.TropDeTentativesException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

/**
 * Limitation des tentatives de connexion, a deux niveaux :
 *
 * - par compte : le compteur n'est cree que pour un compte existant, afin de ne pas
 *   pouvoir verrouiller un email inconnu par deni de service ;
 * - par adresse IP : toutes les tentatives sont comptees, y compris sur des
 *   comptes inexistants, ce qui bloque les attaques par dictionnaire.
 *
 * Sur une connexion reussie, seul le compteur du compte est remis a zero. Le
 * compteur par IP n'est PAS reinitialise : sinon, une seule adresse valide
 * suffirait a lever la protection contre les attaques par dictionnaire.
 *
 * Concurrence : les compteurs sont lus avec un verrou d'ecriture, donc des echecs
 * simultanes s'additionnent au lieu de s'ecraser. Si deux requetes creent le meme
 * compteur au meme instant, la contrainte d'unicite en refuse une, qui est rejouee
 * dans une nouvelle transaction.
 */
@Service
public class BruteForceService {

    private final TentativeConnexionRepository repository;
    private final SecurityProperties properties;
    private final TransactionTemplate transactionIndependante;

    public BruteForceService(TentativeConnexionRepository repository,
                             SecurityProperties properties,
                             PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.properties = properties;
        // REQUIRES_NEW : ces compteurs doivent etre persistes meme si la transaction
        // de connexion est annulee par l'echec du login. Sans cela, le compteur ne
        // remonterait jamais et la protection serait inoperante.
        this.transactionIndependante = new TransactionTemplate(transactionManager);
        this.transactionIndependante.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Verifie le verrouillage par IP avant meme de toucher a la base des comptes. */
    @Transactional(readOnly = true)
    public void verifierAdresseIp(String adresseIp, LocalDateTime maintenant) {
        if (adresseIp == null) {
            return;
        }
        TentativeConnexion tentative = repository.findByPorteeEtCle(PorteeTentative.ADRESSE_IP, adresseIp).orElse(null);
        if (tentative != null && tentative.estVerrouille(maintenant)) {
            throw new TropDeTentativesException(
                    "Trop de tentatives de connexion. Reessayez dans quelques minutes.");
        }
    }

    /** Vrai si le compte est verrouille par trop d'echecs. */
    @Transactional(readOnly = true)
    public boolean estCompteVerrouille(String email, LocalDateTime maintenant) {
        if (email == null) {
            return false;
        }
        TentativeConnexion tentative = repository.findByPorteeEtCle(PorteeTentative.COMPTE, email).orElse(null);
        return tentative != null && tentative.estVerrouille(maintenant);
    }

    /**
     * Enregistre un echec : par compte si {@code compteComptabilise} est vrai, et toujours
     * par IP. Execute dans une transaction independante de celle de l'appelant.
     */
    public void enregistrerEchec(String email, String adresseIp, boolean compteComptabilise,
                                 LocalDateTime maintenant) {
        try {
            transactionIndependante.executeWithoutResult(
                    status -> incrementer(email, adresseIp, compteComptabilise, maintenant));
        } catch (DataIntegrityViolationException creationConcurrente) {
            // Une requete simultanee vient de creer le compteur : il existe maintenant,
            // la seconde tentative le trouvera et l'incrementera.
            transactionIndependante.executeWithoutResult(
                    status -> incrementer(email, adresseIp, compteComptabilise, maintenant));
        }
    }

    private void incrementer(String email, String adresseIp, boolean compteComptabilise,
                             LocalDateTime maintenant) {
        if (compteComptabilise && email != null) {
            TentativeConnexion parCompte = chargerOuCreer(PorteeTentative.COMPTE, email, adresseIp);
            parCompte.enregistrerEchec(properties.maxFailedAttempts(), properties.lockoutDuration(), maintenant);
            repository.save(parCompte);
        }
        if (adresseIp != null) {
            TentativeConnexion parIp = chargerOuCreer(PorteeTentative.ADRESSE_IP, adresseIp, adresseIp);
            parIp.enregistrerEchec(properties.maxFailedAttemptsPerIp(), properties.ipLockoutDuration(), maintenant);
            repository.save(parIp);
        }
    }

    /** Connexion reussie : on leve le verrouillage du compte, pas celui de l'IP. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reinitialiserCompte(String email, LocalDateTime maintenant) {
        if (email == null) {
            return;
        }
        repository.findByPorteeEtClePourMiseAJour(PorteeTentative.COMPTE, email).ifPresent(parCompte -> {
            parCompte.reinitialiser();
            repository.save(parCompte);
        });
    }

    /** Deverrouillage manuel par un administrateur. */
    @Transactional
    public void deverrouiller(String email) {
        repository.findByPorteeEtClePourMiseAJour(PorteeTentative.COMPTE, email).ifPresent(parCompte -> {
            parCompte.reinitialiser();
            repository.save(parCompte);
        });
    }

    private TentativeConnexion chargerOuCreer(PorteeTentative portee, String cle, String adresseIp) {
        return repository.findByPorteeEtClePourMiseAJour(portee, cle)
                .orElseGet(() -> TentativeConnexion.creer(portee, cle, adresseIp));
    }
}
