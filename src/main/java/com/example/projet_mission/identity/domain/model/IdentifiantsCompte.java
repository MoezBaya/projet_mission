package com.example.projet_mission.identity.domain.model;

/**
 * Partie sensible d'un compte : hash du mot de passe et role.
 *
 * Volontairement separee de Utilisateur (profil) pour que le hash ne circule
 * pas dans les vues de lecture (ChauffeurView, LoginResult...) et ne puisse pas
 * etre serialise par accident.
 */
public record IdentifiantsCompte(Long utilisateurId,
                                 String email,
                                 String hashMotDePasse,
                                 Role role) {
}
