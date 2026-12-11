-- Alignement d'une base creee par l'ancienne version (Hibernate ddl-auto=update).
-- Sur une base neuve, V1 produit deja le bon schema et cette migration ne change rien :
-- chaque instruction est idempotente.

-- 1. La colonne du hash s'appelait mot_de_passe : elle est renommee hash_mot_de_passe.
SET @ancienne_colonne = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'utilisateur' AND COLUMN_NAME = 'mot_de_passe');
SET @sql = IF(@ancienne_colonne > 0,
    'ALTER TABLE utilisateur CHANGE COLUMN mot_de_passe hash_mot_de_passe VARCHAR(100) NOT NULL',
    'SELECT 1');
PREPARE etape FROM @sql;
EXECUTE etape;
DEALLOCATE PREPARE etape;

-- 2. Hibernate 6 cree les enums en colonnes ENUM(...) natives sous MySQL ; le schema
--    cible les attend en VARCHAR (ddl-auto=validate). MODIFY conserve les valeurs.
ALTER TABLE utilisateur MODIFY COLUMN role VARCHAR(30) NOT NULL;
ALTER TABLE vehicule MODIFY COLUMN statut VARCHAR(20) NOT NULL;

-- 3. Cle etrangere chauffeur -> utilisateur, absente de l'ancienne base.
--    Echoue si un chauffeur pointe vers un compte supprime : corriger ces lignes d'abord.
SET @fk_absente = (
    SELECT COUNT(*) = 0 FROM information_schema.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chauffeur'
      AND CONSTRAINT_TYPE = 'FOREIGN KEY' AND CONSTRAINT_NAME = 'fk_chauffeur_utilisateur');
SET @sql = IF(@fk_absente,
    'ALTER TABLE chauffeur ADD CONSTRAINT fk_chauffeur_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE etape FROM @sql;
EXECUTE etape;
DEALLOCATE PREPARE etape;
