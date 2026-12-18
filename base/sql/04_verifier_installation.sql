\set ON_ERROR_STOP on
SET search_path = immoconnect;
\echo '--- Vérification de la base IMMOConnect ---'
SELECT 'Tables du compartiment immoconnect' AS element, count(*)::text AS valeur, '26 attendues' AS attendu
  FROM information_schema.tables WHERE table_schema = 'immoconnect' AND table_type = 'BASE TABLE'
UNION ALL SELECT 'Tables du compartiment administration', count(*)::text, '2 attendues'
  FROM information_schema.tables WHERE table_schema = 'administration' AND table_type = 'BASE TABLE'
UNION ALL SELECT 'Administrateurs', count(*)::text, '1 au départ, puis ceux créés dans l''application' FROM administration.administrateurs
UNION ALL SELECT 'Propriétaires et locataires', count(*)::text, '0 au départ, puis selon les inscriptions' FROM utilisateurs
UNION ALL SELECT 'Réglages de la plateforme', count(*)::text, '15' FROM parametres_plateforme
UNION ALL SELECT 'Plans d''abonnement', count(*)::text, '3' FROM plans_abonnement
UNION ALL SELECT 'Biens', count(*)::text, '0 au départ' FROM biens
UNION ALL SELECT 'Paiements', count(*)::text, '0 au départ' FROM paiements
UNION ALL SELECT 'Lignes du journal d''activité', count(*)::text, '0 au départ, puis toujours plus' FROM journal_activite
UNION ALL SELECT 'Lignes du journal d''administration', count(*)::text, '1 au départ, puis toujours plus' FROM administration.journal_administration
UNION ALL SELECT 'Version de PostgreSQL', current_setting('server_version'), '18 recommandée (16 et plus acceptées)';
