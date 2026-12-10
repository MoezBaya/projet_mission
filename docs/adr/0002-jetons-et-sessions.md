# ADR 0002 - Access token court et refresh token rotatif

**Statut** : accepte

## Contexte
Un JWT unique de 24 h ne peut ni etre revoque ni limiter les degats d'un vol.

## Decision
- Access token de 15 minutes, claim `typ=ACCESS`, jamais stocke.
- Refresh token de 7 jours, `typ=REFRESH`, stocke sous forme de SHA-256, rotatif.
- Les jetons d'une meme connexion forment une famille : rejouer un jeton deja consomme
  revoque toute la famille.
- Le verrouillage et la rotation s'appuient sur des verrous d'ecriture en base pour rester
  exacts sous charge concurrente.

## Consequences
- Un access token reste valide jusqu'a 15 minutes apres la deconnexion ; le filtre recharge
  toutefois le compte a chaque requete, donc un compte supprime ou desactive est refuse aussitot.
- Deux onglets qui rafraichissent le meme jeton au meme instant peuvent declencher la
  detection de rejeu et forcer une reconnexion : compromis accepte en faveur de la securite.
