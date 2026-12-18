\set ON_ERROR_STOP on
BEGIN;
REVOKE ALL ON DATABASE immoconnect FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE immoconnect TO immoconnect_app, immoconnect_admin;
REVOKE ALL ON SCHEMA immoconnect, administration FROM PUBLIC;
REVOKE ALL ON SCHEMA public FROM PUBLIC;

GRANT USAGE ON SCHEMA immoconnect TO immoconnect_app;
GRANT SELECT, INSERT, UPDATE ON immoconnect.preferences, immoconnect.codes_otp, immoconnect.notifications, immoconnect.logements, immoconnect.photos, immoconnect.codes_invitation, immoconnect.contrats, immoconnect.echeances, immoconnect.paiements, immoconnect.recus, immoconnect.comptes_reception, immoconnect.conversations, immoconnect.messages, immoconnect.reclamations, immoconnect.reclamation_images, immoconnect.messages_litige, immoconnect.demandes_service_client, immoconnect.messages_service_client, immoconnect.abonnements TO immoconnect_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA immoconnect TO immoconnect_app;
GRANT SELECT ON immoconnect.plans_abonnement, immoconnect.parametres_plateforme TO immoconnect_app;
GRANT SELECT, INSERT ON immoconnect.utilisateurs TO immoconnect_app;
GRANT UPDATE (telephone, email, mot_de_passe_hache, nom, prenom, role, statut, inscrit_le, derniere_connexion, tentatives_echouees, verrouille_jusqu_a, supprime_le) ON immoconnect.utilisateurs TO immoconnect_app;
GRANT SELECT, INSERT ON immoconnect.biens TO immoconnect_app;
GRANT UPDATE (proprietaire_id, type, nom, description, nombre_niveaux, commune, quartier, rue_repere, precisions, statut, cree_le, publie_le) ON immoconnect.biens TO immoconnect_app;
GRANT SELECT, INSERT ON immoconnect.pieces_administratives TO immoconnect_app;
GRANT SELECT, INSERT ON immoconnect.litiges TO immoconnect_app;
GRANT UPDATE (statut, clos_le) ON immoconnect.litiges TO immoconnect_app;
GRANT SELECT, INSERT ON immoconnect.journal_activite TO immoconnect_app;
GRANT DELETE ON immoconnect.photos, immoconnect.codes_otp, immoconnect.reclamation_images TO immoconnect_app;

GRANT USAGE ON SCHEMA immoconnect, administration TO immoconnect_admin;
GRANT SELECT ON ALL TABLES IN SCHEMA immoconnect TO immoconnect_admin;
GRANT UPDATE (statut, piece_examinee, tentatives_echouees, verrouille_jusqu_a) ON immoconnect.utilisateurs TO immoconnect_admin;
GRANT UPDATE (statut, motif_refus, verifiee_par, verifiee_le) ON immoconnect.pieces_administratives TO immoconnect_admin;
GRANT UPDATE (propriete_examinee) ON immoconnect.biens TO immoconnect_admin;
GRANT UPDATE (statut, notes, clos_le) ON immoconnect.litiges TO immoconnect_admin;
GRANT INSERT ON immoconnect.messages_litige, immoconnect.messages_service_client, immoconnect.notifications TO immoconnect_admin;
GRANT UPDATE (statut, close_le) ON immoconnect.demandes_service_client TO immoconnect_admin;
GRANT UPDATE (statut) ON immoconnect.abonnements TO immoconnect_admin;
GRANT INSERT, UPDATE ON immoconnect.plans_abonnement TO immoconnect_admin;
GRANT UPDATE (valeur) ON immoconnect.parametres_plateforme TO immoconnect_admin;
GRANT USAGE, SELECT ON SEQUENCE immoconnect.messages_litige_id_seq, immoconnect.messages_service_client_id_seq,
      immoconnect.notifications_id_seq, immoconnect.plans_abonnement_id_seq TO immoconnect_admin;
GRANT SELECT, INSERT, UPDATE ON administration.administrateurs TO immoconnect_admin;
GRANT SELECT, INSERT ON administration.journal_administration TO immoconnect_admin;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA administration TO immoconnect_admin;

ALTER ROLE immoconnect_app IN DATABASE immoconnect SET search_path = immoconnect;
ALTER ROLE immoconnect_app IN DATABASE immoconnect SET timezone = 'Africa/Abidjan';
ALTER ROLE immoconnect_admin IN DATABASE immoconnect SET search_path = immoconnect, administration;
ALTER ROLE immoconnect_admin IN DATABASE immoconnect SET timezone = 'Africa/Abidjan';
COMMIT;
