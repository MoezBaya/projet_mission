package com.example.projet_mission.chauffeur.application;

import com.example.projet_mission.chauffeur.application.command.CreerChauffeurCommand;
import com.example.projet_mission.chauffeur.application.command.ModifierChauffeurCommand;
import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import com.example.projet_mission.identity.application.UtilisateurService;
import com.example.projet_mission.identity.application.command.CreerUtilisateurCommand;
import com.example.projet_mission.identity.application.command.ModifierProfileCommand;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ChauffeurService {

    private final ChauffeurRepository repository;
    private final UtilisateurService utilisateurService;

    public ChauffeurService(ChauffeurRepository repository, UtilisateurService utilisateurService) {
        this.repository = repository;
        this.utilisateurService = utilisateurService;
    }

    /** Crée le compte (rôle CHAUFFEUR imposé ici) puis le profil, dans une seule transaction. */
    @Transactional
    public ChauffeurView creer(CreerChauffeurCommand cmd) {
        verifierPermisDisponible(cmd.numeroPermis(), null);

        Utilisateur compte = utilisateurService.creer(new CreerUtilisateurCommand(
                cmd.nom(), cmd.prenom(), cmd.cin(), cmd.email(), cmd.telephone(), cmd.motDePasse(), Role.CHAUFFEUR));

        Chauffeur chauffeur = new Chauffeur();
        chauffeur.setUtilisateurId(compte.getId());
        chauffeur.modifierPermis(cmd.numeroPermis(), cmd.categoriePermis(), cmd.datePermis());
        chauffeur.setDisponible(true);
        return new ChauffeurView(repository.save(chauffeur), compte);
    }

    @Transactional
    public ChauffeurView modifier(Long id, ModifierChauffeurCommand cmd) {
        Chauffeur chauffeur = charger(id);
        verifierPermisDisponible(cmd.numeroPermis(), id);

        Utilisateur compte = utilisateurService.modifierProfil(chauffeur.getUtilisateurId(),
                new ModifierProfileCommand(cmd.nom(), cmd.prenom(), cmd.telephone()));
        chauffeur.modifierPermis(cmd.numeroPermis(), cmd.categoriePermis(), cmd.datePermis());
        return new ChauffeurView(repository.save(chauffeur), compte);
    }

    @Transactional
    public ChauffeurView changerDisponibilite(Long id, boolean disponible) {
        Chauffeur chauffeur = charger(id);
        chauffeur.setDisponible(disponible);
        Chauffeur sauvegarde = repository.save(chauffeur);
        return new ChauffeurView(sauvegarde, utilisateurService.trouver(sauvegarde.getUtilisateurId()));
    }

    /** Supprime le profil puis le compte associé. Échoue (409) si le chauffeur est référencé par une mission. */
    @Transactional
    public void supprimer(Long id) {
        Chauffeur chauffeur = charger(id);
        repository.deleteById(id);
        utilisateurService.supprimer(chauffeur.getUtilisateurId());
    }

    @Transactional(readOnly = true)
    public ChauffeurView trouver(Long id) {
        Chauffeur chauffeur = charger(id);
        return new ChauffeurView(chauffeur, utilisateurService.trouver(chauffeur.getUtilisateurId()));
    }

    @Transactional(readOnly = true)
    public List<ChauffeurView> lister() {
        List<Chauffeur> chauffeurs = repository.findAll();
        Map<Long, Utilisateur> comptes = utilisateurService
                .trouverParIds(chauffeurs.stream().map(Chauffeur::getUtilisateurId).toList())
                .stream()
                .collect(Collectors.toMap(Utilisateur::getId, Function.identity()));
        return chauffeurs.stream()
                .map(c -> new ChauffeurView(c, comptes.get(c.getUtilisateurId())))
                .toList();
    }

    /** Utilisé par le module mission avant une affectation. */
    @Transactional(readOnly = true)
    public void verifierDisponible(Long chauffeurId) {
        if (!charger(chauffeurId).isDisponible()) {
            throw new BusinessException("Le chauffeur " + chauffeurId + " n'est pas disponible");
        }
    }

    private Chauffeur charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Chauffeur introuvable : " + id));
    }

    private void verifierPermisDisponible(String numeroPermis, Long idExclu) {
        if (repository.existsByNumeroPermis(numeroPermis, idExclu)) {
            throw new ConflictException("Un chauffeur avec ce numéro de permis existe déjà");
        }
    }
}
