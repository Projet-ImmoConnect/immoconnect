\set ON_ERROR_STOP on

CREATE ROLE immoconnect_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
\if :{?mot_de_passe_app}
ALTER ROLE immoconnect_app PASSWORD :'mot_de_passe_app';
\else
\echo 'Choisissez le mot de passe du compte immoconnect_app (il ne s''affiche pas) :'
\password immoconnect_app
\endif

CREATE ROLE immoconnect_admin LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
\if :{?mot_de_passe_admin_backend}
ALTER ROLE immoconnect_admin PASSWORD :'mot_de_passe_admin_backend';
\else
\echo 'Choisissez le mot de passe du compte immoconnect_admin, différent du précédent (il ne s''affiche pas) :'
\password immoconnect_admin
\endif

CREATE DATABASE immoconnect WITH ENCODING 'UTF8' TEMPLATE template0;
ALTER DATABASE immoconnect SET timezone TO 'Africa/Abidjan';
\echo 'Étape 00 terminée : comptes immoconnect_app et immoconnect_admin, base immoconnect créés.'
