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

        this.transactionIndependante = new TransactionTemplate(transactionManager);
        this.transactionIndependante.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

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

    @Transactional(readOnly = true)
    public boolean estCompteVerrouille(String email, LocalDateTime maintenant) {
        if (email == null) {
            return false;
        }
        TentativeConnexion tentative = repository.findByPorteeEtCle(PorteeTentative.COMPTE, email).orElse(null);
        return tentative != null && tentative.estVerrouille(maintenant);
    }


    public void enregistrerEchec(String email, String adresseIp, boolean compteComptabilise,
                                 LocalDateTime maintenant) {
        try {
            transactionIndependante.executeWithoutResult(
                    status -> incrementer(email, adresseIp, compteComptabilise, maintenant));
        } catch (DataIntegrityViolationException creationConcurrente) {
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
