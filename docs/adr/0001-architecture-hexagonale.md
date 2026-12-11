# ADR 0001 - Architecture hexagonale par module

**Statut** : accepte

## Contexte
L'API gere des comptes, des chauffeurs et des vehicules. La logique metier (verrouillage,
rotation de jetons, politique de mot de passe) doit rester testable sans base ni Spring.

## Decision
Chaque module (`identity`, `chauffeur`, `vehicule`) est decoupe en `domain` (modele et ports),
`application` (cas d'usage) et `infrastructure` (web, persistance JPA, securite). Le domaine ne
depend ni de Spring Security ni de JPA ; les adaptateurs implementent les ports.

## Consequences
- Les services s'ecrivent avec des doublures en memoire (voir `AuthServiceTest`).
- Un mapper est necessaire entre entite JPA et modele de domaine.
- Les verrous de base (`FOR UPDATE`) sont exposes comme des methodes explicites du port
  (`findByJtiPourMiseAJour`) : le domaine dit ce qu'il exige, l'adaptateur dit comment.
