package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;
import com.example.projet_mission.identity.domain.model.Role;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class UtilisateurRepositoryAdapter implements UtilisateurRepository {

    /** Valeur jamais attribuee par IDENTITY : sert de « aucun id exclu ». */
    private static final long AUCUN_ID = -1L;

    private final UtilisateurJpaRepository jpaRepository;
    private final UtilisateurMapper mapper;

    public UtilisateurRepositoryAdapter(UtilisateurJpaRepository jpaRepository, UtilisateurMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * hashMotDePasse nul ou vide : le hash deja enregistre est conserve.
     * Cela evite d'effacer le mot de passe lors d'une simple mise a jour de profil.
     */
    @Override
    public Utilisateur save(Utilisateur utilisateur, String hashMotDePasse) {
        UtilisateurJpaEntity entity = mapper.toEntity(utilisateur);

        if (hashMotDePasse != null && !hashMotDePasse.isBlank()) {
            entity.setHashMotDePasse(hashMotDePasse);
        } else if (utilisateur.getId() != null) {
            jpaRepository.findById(utilisateur.getId())
                    .ifPresent(existant -> entity.setHashMotDePasse(existant.getHashMotDePasse()));
        }

        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Utilisateur> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<IdentifiantsCompte> findIdentifiantsParEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(e -> new IdentifiantsCompte(e.getId(), e.getEmail(), e.getHashMotDePasse(), e.getRole()));
    }

    @Override
    public List<Utilisateur> findAllByIds(Collection<Long> ids) {
        return jpaRepository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Utilisateur> findAllByRoleNot(Role role) {
        return jpaRepository.findAllByRoleNot(role).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByRole(Role role) {
        return jpaRepository.existsByRole(role);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByCin(String cin, Long idExclu) {
        return jpaRepository.existsByCinAndIdNot(cin, idExclu == null ? AUCUN_ID : idExclu);
    }

    @Override
    public boolean existsByEmail(String email, Long idExclu) {
        return jpaRepository.existsByEmailAndIdNot(email, idExclu == null ? AUCUN_ID : idExclu);
    }

    @Override
    public boolean existsByTelephone(String telephone, Long idExclu) {
        return jpaRepository.existsByTelephoneAndIdNot(telephone, idExclu == null ? AUCUN_ID : idExclu);
    }
}
