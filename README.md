# projet_mission - API de gestion des missions

API REST Spring Boot 4.2 / Java 21, architecture hexagonale (Ports & Adapters).
Modules : `identity` (comptes, securite), `chauffeur`, `vehicule`, `shared` (kernel technique).

## Demarrer en local

```bash
# 1. Generer la cle JWT (32 octets minimum, en Base64)
export JWT_SECRET=$(openssl rand -base64 32)

# 2. Variables de la base
export DB_USERNAME=mission_app
export DB_PASSWORD=un-mot-de-passe-solide

# 3. Creer la base puis demarrer
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Flyway cree le schema au demarrage (`src/main/resources/db/migration/`).

**Base creee par l'ancienne version** (Hibernate `ddl-auto=update`) : sauvegarder la base,
puis demarrer normalement. Flyway s'initialise a la version 0, `V1` ne cree que les tables
manquantes et `V2` renomme `mot_de_passe` en `hash_mot_de_passe`, convertit les colonnes
ENUM en VARCHAR et ajoute la cle etrangere `chauffeur -> utilisateur`. Les anciens hashs
BCrypt sans prefixe restent valides et sont re-haches au prochain login.
Un compte DIRECTEUR de bootstrap est cree si les variables suivantes sont definies :

```bash
export BOOTSTRAP_DIRECTEUR_EMAIL=...
export BOOTSTRAP_DIRECTEUR_PASSWORD=...
export BOOTSTRAP_DIRECTEUR_CIN=12345678
export BOOTSTRAP_DIRECTEUR_TELEPHONE=+21620123456
```

## Endpoints d'authentification

| Methode | Route | Effet |
|---|---|---|
| POST | `/v1/api/login` | Renvoie un access token (15 min) et un refresh token (7 jours) |
| POST | `/v1/api/refresh` | Rotation : le refresh token fourni est invalide, un nouveau est renvoye |
| POST | `/v1/api/logout` | Revoque la famille de jetons du refresh token fourni |
| POST | `/v1/api/logout-all` | Revoque tous les refresh tokens du compte |

Exemple :

```bash
curl -X POST http://localhost:8080/v1/api/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"moez@exemple.tn","password":"MotDePasse1!Fort"}'
```

## Tests

```bash
./mvnw test
```

Les tests utilisent une base H2 en memoire : aucun serveur MySQL n'est necessaire.

## Documentation

- `SECURITY.md` - les mesures de securite en place et leur justification
- `docs/adr/` - decisions d'architecture
