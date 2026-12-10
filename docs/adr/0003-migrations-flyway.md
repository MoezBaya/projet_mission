# ADR 0003 - Schema gere par Flyway, jamais par Hibernate

**Statut** : accepte

## Decision
`spring.jpa.hibernate.ddl-auto=validate` : Hibernate verifie le schema mais ne le modifie pas.
Toute evolution passe par une migration versionnee `V<n>__description.sql`, qui n'est jamais
modifiee apres application.

## Base heritee
Les bases creees par l'ancienne version (`ddl-auto=update`) sont reprises avec
`baseline-on-migrate=true` et `baseline-version=0` : `V1` (idempotent) cree les tables
manquantes, `V2` aligne le reste. Les tests utilisent H2 avec Flyway desactive.
