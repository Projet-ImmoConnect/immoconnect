\set ON_ERROR_STOP on
\encoding UTF8
\ir 00_role_et_base.sql
\connect immoconnect
\ir 01_tables.sql
\echo 'Étape 01 terminée : 28 tables en deux compartiments (immoconnect et administration), contrôles, index et déclencheurs créés.'
\ir 02_droits.sql
\echo 'Étape 02 terminée : droits des comptes immoconnect_app et immoconnect_admin appliqués.'
\ir 03_donnees_initiales.sql
\ir 04_verifier_installation.sql
