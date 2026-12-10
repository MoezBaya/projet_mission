-- Schema initial. Chaque CREATE TABLE est IF NOT EXISTS : sur une base creee auparavant par
-- Hibernate (ddl-auto=update), Flyway est initialise a la version 0 puis cette migration
-- ne cree que les tables manquantes (jeton_rafraichissement, tentative_connexion).
-- Apres application sur une base, ne plus modifier ce fichier : ajouter V3, V4...

CREATE TABLE IF NOT EXISTS utilisateur (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    nom               VARCHAR(100) NOT NULL,
    prenom            VARCHAR(100) NOT NULL,
    cin               VARCHAR(8)   NOT NULL,
    email             VARCHAR(150) NOT NULL,
    telephone         VARCHAR(20)  NOT NULL,
    hash_mot_de_passe VARCHAR(100) NOT NULL,
    role              VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateur_cin (cin),
    UNIQUE KEY uk_utilisateur_email (email),
    UNIQUE KEY uk_utilisateur_telephone (telephone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vehicule (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    immatriculation VARCHAR(20) NOT NULL,
    marque          VARCHAR(50) NOT NULL,
    modele          VARCHAR(50) NOT NULL,
    capacite        INT         NOT NULL,
    kilometrage     BIGINT      NOT NULL,
    statut          VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vehicule_immatriculation (immatriculation)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- La cle etrangere garantit l'integrite : impossible d'avoir un chauffeur sans compte.
CREATE TABLE IF NOT EXISTS chauffeur (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    utilisateur_id  BIGINT       NOT NULL,
    numero_permis   VARCHAR(30)  NOT NULL,
    categorie_permis VARCHAR(10) NOT NULL,
    date_permis     DATE         NOT NULL,
    disponible      BIT(1)       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_chauffeur_utilisateur (utilisateur_id),
    UNIQUE KEY uk_chauffeur_numero_permis (numero_permis),
    CONSTRAINT fk_chauffeur_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Jetons de rafraichissement : seul le SHA-256 du jeton est stocke.
CREATE TABLE IF NOT EXISTS jeton_rafraichissement (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    utilisateur_id    BIGINT       NOT NULL,
    jti               VARCHAR(36)  NOT NULL,
    hash_jeton        VARCHAR(64)  NOT NULL,
    famille_id        VARCHAR(36)  NOT NULL,
    expire_le         DATETIME(6)  NOT NULL,
    revoque_le        DATETIME(6)  NULL,
    remplace_par_jti  VARCHAR(36)  NULL,
    utilise           BIT(1)       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_jeton_jti (jti),
    KEY idx_jeton_famille (famille_id),
    KEY idx_jeton_utilisateur (utilisateur_id),
    CONSTRAINT fk_jeton_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Compteurs d'echecs de connexion (par compte et par adresse IP).
CREATE TABLE IF NOT EXISTS tentative_connexion (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    portee                  VARCHAR(20)  NOT NULL,
    cle                     VARCHAR(150) NOT NULL,
    adresse_ip              VARCHAR(45)  NULL,
    nombre_echecs           INT          NOT NULL,
    derniere_tentative_le   DATETIME(6)  NULL,
    verrouille_jusqua       DATETIME(6)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tentative_portee_cle (portee, cle)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
