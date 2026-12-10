# Securite - ce qui est en place et pourquoi

Chaque mesure correspond a un constat de la revue d'architecture du 10 decembre 2026.

## Correspondance avec la revue

| Constat | Mesure appliquee | Fichiers |
|---|---|---|
| **D1** Entite JPA fantome sur la table `vehicule` | Fichier supprime | `vehicule/entity/Vehicule.java` (supprime) |
| **D2** Secret JWT versionne dans Git | Cle lue dans `JWT_SECRET`, l'application refuse de demarrer si absente ou < 32 octets | `application.properties`, `JwtProperties`, `JwtService` |
| **D3** Aucune revocation, token de 24 h | Access token 15 min + refresh token rotatif, revoable, detection de rejeu | `AuthService`, `RefreshToken*` |
| **D4** DEBUG et show-sql en production | Profils `dev` / `prod` separes | `application-dev.properties`, `application-prod.properties` |
| **D5** Pas d'anti-brute-force | Verrouillage par compte (5 echecs / 15 min) et par IP (20 echecs / 1 h) | `BruteForceService`, `TentativeConnexion*` |
| **D6** Oracle de temporisation | Hash factice : un email inexistant est verifie avec le meme cout qu'un email valide | `PasswordHasher.hashFactice()`, `SpringPasswordHasher`, `AuthService.login` |
| **D7** MySQL root sans mot de passe | `DB_USERNAME` / `DB_PASSWORD` en variables d'environnement | `application.properties` |
| **D8** Aucune cle etrangere | Contraintes FK dans la migration Flyway | `db/migration/V1__init.sql` |
| **D9** Hash dans le modele de domaine | Le hash vit dans `IdentifiantsCompte`, le profil `Utilisateur` ne le contient pas | `Utilisateur`, `IdentifiantsCompte` |
| **D10** IP falsifiable via `X-Forwarded-For` | L'en-tete n'est plus jamais lu par l'application ; l'IP vient de la connexion, reecrite par Tomcat uniquement pour un proxy declare | `AdresseIpClient`, `application.properties` |
| **D11** Le verrouillage revelait l'existence d'un compte | Un compte verrouille repond comme un mauvais mot de passe (401, meme message, meme cout) | `AuthService.login` |
| **D12** Migration d'une base existante | Flyway initialise a la version 0 ; V1 idempotent ; V2 renomme la colonne, convertit les enums, ajoute la cle etrangere | `V1__init.sql`, `V2__alignement_base_existante.sql` |
| **D13** Courses sur les compteurs et la rotation | Verrou d'ecriture sur les lignes, rejeu apres creation concurrente | `BruteForceService`, `*JpaRepository` |
| **D14** Tables de securite jamais purgees | Purge planifiee quotidienne | `PurgeSecuritePlanifiee` |

## Principes appliques

### 1. Aucun secret dans le depot

```properties
app.jwt.secret=${JWT_SECRET:}
spring.datasource.password=${DB_PASSWORD:}
```

L'application **refuse de demarrer** si `JWT_SECRET` est absent ou fait moins de
32 octets : l'echec est visible au deploiement, pas en production a 3 h du matin.

### 2. Jetons courts, refresh rotatif

- **Access token** : 15 minutes, porte `typ=ACCESS`, `jti`, `iss`.
- **Refresh token** : 7 jours, porte `typ=REFRESH`, `jti`.
- La claim `typ` empeche d'utiliser un refresh token comme access token.
- Seul le **SHA-256** du refresh token est stocke en base : si la base est volee,
  les jetons enregistres ne sont pas reutilisables.
- Chaque rotation conserve la **famille** du jeton. Un rejeu (jeton deja consomme
  re-presente) revoque toute la famille et force une nouvelle authentification.

### 3. Anti-brute-force a deux niveaux

| Portee | Seuil | Duree | Cle |
|---|---|---|---|
| Compte | 5 echecs | 15 min | email |
| Adresse IP | 20 echecs | 1 h | IP |

Le compteur par compte n'est cree que pour un **compte existant** : on ne peut pas
verrouiller un email inconnu par deni de service. Une connexion reussie remet a
zero le compteur du compte mais **pas** celui de l'IP.

Un compte verrouille recoit **exactement la meme reponse** qu'un mauvais mot de passe
ou qu'un email inexistant : 401, meme message, meme cout de hachage, et meme le bon
mot de passe est refuse. Sinon, les 5 premiers essais suffiraient a savoir si un email
existe. Le verrouillage n'est visible que dans le journal d'audit. Pendant un
verrouillage, les nouvelles tentatives ne le prolongent pas (un tiers ne peut pas
l'entretenir) mais restent comptees pour l'IP.

**Adresse IP.** `X-Forwarded-For` est fourni par le client : le lire tel quel
permettrait de contourner le verrouillage par IP en le changeant a chaque requete, ou
de faire bloquer l'adresse d'un tiers. L'application utilise donc uniquement
`getRemoteAddr()`. Derriere un reverse proxy, regler :

```bash
FORWARD_HEADERS_STRATEGY=native
TRUSTED_PROXIES=10\.0\.0\.5      # expression reguliere des adresses du proxy
```

Tomcat ne reecrit alors l'adresse que si la requete vient d'un proxy de confiance.
(Attention : `framework`, utilise avant, ne change **pas** l'adresse distante.)

**Concurrence.** Les compteurs et les refresh tokens sont lus avec un verrou
d'ecriture : des echecs simultanes s'additionnent, et deux rafraichissements
simultanes du meme jeton sont serialises (le second est vu comme un rejeu).

Le comptage est enregistre en `REQUIRES_NEW` : il survit a l'annulation de la
transaction de connexion, ce qui est indispensable pour que le compteur monte.

### 4. Mots de passe

- BCrypt cout 12 via `DelegatingPasswordEncoder` (prefixe `{bcrypt}` stocke avec
  le hash, donc migration d'algorithme possible sans re-hacher les comptes).
- Rehachage automatique au prochain login si le cout a change.
- Politique : 12 caracteres minimum, 72 maximum (limite BCrypt), une minuscule,
  une majuscule, un chiffre, un caractere special, ni le nom ni l'email.
- Changement de mot de passe = revocation de toutes les sessions ouvertes.

### 5. Journalisation d'audit

Chaque evenement de securite est trace par `SecurityAuditLogger` :
type, email, IP, resultat. **Aucun mot de passe ni jeton n'est journalise.**

### 6. En-tetes HTTP

`Content-Type-Options`, `X-Frame-Options: DENY`, `Cache-Control: no-store`,
HSTS (1 an, sous-domaines inclus).

## Ce qui reste a faire cote serveur

Ces elements dependent de l'infrastructure, pas du code :

1. **Tourner le secret JWT** : l'ancien etait dans l'historique Git, il est donc
   public. Generer une nouvelle cle et la distribuer par variable d'environnement.
2. **Purger l'historique** si le depot a ete partage (`git filter-repo`).
3. **Servir en HTTPS** derriere un reverse proxy, avec
   `FORWARD_HEADERS_STRATEGY=native` et `TRUSTED_PROXIES` pour obtenir la vraie IP client.
4. **Base de donnees** : utilisateur applicatif dedie, moins de privileges
   (pas de `DROP`), acces limite au reseau interne.
5. **Sauvegardes** : la table `jeton_rafraichissement` contient des jetons
   hache ; elle merite la meme protection que la table des comptes.
