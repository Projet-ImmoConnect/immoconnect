\set ON_ERROR_STOP on
SET search_path = immoconnect;
BEGIN;

CREATE FUNCTION pg_temp.doit_refuser(p_nom text, p_compte text, p_requete text) RETURNS text
LANGUAGE plpgsql AS $$
BEGIN
    BEGIN
        IF p_compte IS NOT NULL THEN EXECUTE format('SET LOCAL ROLE %I', p_compte); END IF;
        EXECUTE p_requete;
    EXCEPTION WHEN OTHERS THEN
        RETURN 'OK  ' || p_nom || '  ->  refusé : ' || SQLERRM;
    END;
    RAISE EXCEPTION 'ÉCHEC du test « % » : la base a accepté une opération interdite.', p_nom;
END $$;

SET LOCAL ROLE immoconnect_app;
INSERT INTO utilisateurs (telephone, email, mot_de_passe_hache, nom, prenom, role, statut) VALUES
 ('0700000001', 'proprio@test.ci',   'haché', 'Test', 'Propriétaire', 'PROPRIETAIRE', 'ACTIF'),
 ('0500000002', 'locataire@test.ci', 'haché', 'Test', 'Locataire',    'LOCATAIRE',    'ACTIF');
INSERT INTO biens (proprietaire_id, type, nom, commune, statut)
 SELECT id, 'IMMEUBLE', 'Immeuble test', 'Yopougon', 'PUBLIE' FROM utilisateurs WHERE telephone = '0700000001';
INSERT INTO logements (bien_id, nom, loyer_fcfa, caution_mois)
 SELECT id, 'Apt 1A', 75000, 2 FROM biens WHERE nom = 'Immeuble test';
INSERT INTO photos (bien_id, chemin_fichier, ordre) SELECT id, 'photos/test.jpg', 1 FROM biens WHERE nom = 'Immeuble test';
INSERT INTO codes_invitation (code, logement_id, cree_par, expire_le)
 SELECT 'K7M-4Q9-2XA', l.id, b.proprietaire_id, now() + interval '7 days'
 FROM logements l JOIN biens b ON b.id = l.bien_id WHERE l.nom = 'Apt 1A';
INSERT INTO contrats (numero, logement_id, locataire_id, debut, duree_mois, loyer_fcfa, jour_echeance, caution_fcfa, statut)
 SELECT 'CT-0001', l.id, u.id, DATE '2027-01-01', 12, 75000, 5, 150000, 'ACCEPTE'
 FROM logements l, utilisateurs u WHERE l.nom = 'Apt 1A' AND u.telephone = '0500000002';
INSERT INTO echeances (contrat_id, periode, montant_fcfa, date_limite, statut)
 SELECT id, '2027-01', 75000, DATE '2027-01-05', 'A_PAYER' FROM contrats WHERE numero = 'CT-0001';
INSERT INTO paiements (reference, contrat_id, echeance_id, type, montant_fcfa, operateur, numero_payeur, nom_payeur, statut, valide_le)
 SELECT 'PAY-000001', c.id, e.id, 'LOYER', 75000, 'WAVE', '0500000002', 'Test Locataire', 'VALIDE', now()
 FROM contrats c JOIN echeances e ON e.contrat_id = c.id WHERE c.numero = 'CT-0001';
INSERT INTO recus (paiement_id, type, numero, code_verification, chemin_pdf)
 SELECT id, 'QUITTANCE_LOYER', 'Q-000001', 'VRF-0001', 'recus/Q-000001.pdf' FROM paiements WHERE reference = 'PAY-000001';
INSERT INTO comptes_reception (proprietaire_id, operateur, numero, titulaire, actif)
 SELECT id, 'ORANGE_MONEY', '0700000001', 'Test Propriétaire', true FROM utilisateurs WHERE telephone = '0700000001';
INSERT INTO journal_activite (action, detail) VALUES ('TEST', 'Ligne ajoutée par le compte de l''application');
UPDATE echeances SET statut = 'PAYE' WHERE periode = '2027-01';
DELETE FROM photos WHERE chemin_fichier = 'photos/test.jpg';
RESET ROLE;
SELECT 'OK  Parcours normal (inscription, bien, logement, code, contrat, échéance, paiement, reçu) accepté' AS resultat;

SELECT pg_temp.doit_refuser('Téléphone déjà utilisé', 'immoconnect_app',
 $q$INSERT INTO utilisateurs (telephone, mot_de_passe_hache, nom, prenom, role) VALUES ('0700000001','h','A','B','LOCATAIRE')$q$) AS resultat
UNION ALL SELECT pg_temp.doit_refuser('Téléphone mal écrit', 'immoconnect_app',
 $q$INSERT INTO utilisateurs (telephone, mot_de_passe_hache, nom, prenom, role) VALUES ('07 00 00','h','A','B','LOCATAIRE')$q$)
UNION ALL SELECT pg_temp.doit_refuser('E-mail déjà utilisé (majuscules)', 'immoconnect_app',
 $q$INSERT INTO utilisateurs (telephone, email, mot_de_passe_hache, nom, prenom, role) VALUES ('0100000009','PROPRIO@test.ci','h','A','B','LOCATAIRE')$q$)
UNION ALL SELECT pg_temp.doit_refuser('Inscription en administrateur', 'immoconnect_app',
 $q$INSERT INTO utilisateurs (telephone, mot_de_passe_hache, nom, prenom, role) VALUES ('0100000008','h','A','B','ADMINISTRATEUR')$q$)
UNION ALL SELECT pg_temp.doit_refuser('Passer un compte en administrateur', 'immoconnect_app',
 $q$UPDATE utilisateurs SET role = 'ADMINISTRATEUR' WHERE telephone = '0500000002'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Rôle inconnu', 'immoconnect_app',
 $q$INSERT INTO utilisateurs (telephone, mot_de_passe_hache, nom, prenom, role) VALUES ('0100000007','h','A','B','GERANT')$q$)
UNION ALL SELECT pg_temp.doit_refuser('Modifier le journal (application)', 'immoconnect_app',
 $q$UPDATE journal_activite SET detail = 'x'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Supprimer le journal (même postgres)', NULL,
 $q$DELETE FROM journal_activite$q$)
UNION ALL SELECT pg_temp.doit_refuser('Vider le journal (même postgres)', NULL,
 $q$TRUNCATE journal_activite$q$)
UNION ALL SELECT pg_temp.doit_refuser('Supprimer un paiement', 'immoconnect_app',
 $q$DELETE FROM paiements$q$)
UNION ALL SELECT pg_temp.doit_refuser('Supprimer un compte utilisateur', 'immoconnect_app',
 $q$DELETE FROM utilisateurs WHERE telephone = '0500000002'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Deuxième contrat accepté sur le même logement', 'immoconnect_app',
 $q$INSERT INTO contrats (numero, logement_id, locataire_id, debut, duree_mois, loyer_fcfa, jour_echeance, caution_fcfa, statut)
    SELECT 'CT-0002', logement_id, locataire_id, debut, 12, 75000, 5, 0, 'ACCEPTE' FROM contrats WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Caution de plus de 2 mois', 'immoconnect_app',
 $q$UPDATE contrats SET caution_fcfa = 225000 WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Jour d''échéance 31', 'immoconnect_app',
 $q$UPDATE contrats SET jour_echeance = 31 WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Numéro de contrat mal écrit', 'immoconnect_app',
 $q$UPDATE contrats SET numero = 'C42' WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Paiement de loyer sans échéance', 'immoconnect_app',
 $q$INSERT INTO paiements (reference, contrat_id, type, montant_fcfa, operateur, numero_payeur, nom_payeur)
    SELECT 'PAY-000002', id, 'LOYER', 75000, 'WAVE', '0500000002', 'X' FROM contrats WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Deuxième paiement validé pour la même échéance', 'immoconnect_app',
 $q$INSERT INTO paiements (reference, contrat_id, echeance_id, type, montant_fcfa, operateur, numero_payeur, nom_payeur, statut, valide_le)
    SELECT 'PAY-000003', contrat_id, echeance_id, 'LOYER', 75000, 'MTN_MOMO', '0500000002', 'X', 'VALIDE', now() FROM paiements WHERE reference = 'PAY-000001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Même référence de paiement deux fois', 'immoconnect_app',
 $q$INSERT INTO paiements (reference, contrat_id, type, montant_fcfa, operateur, numero_payeur, nom_payeur)
    SELECT 'PAY-000001', id, 'CAUTION', 150000, 'WAVE', '0500000002', 'X' FROM contrats WHERE numero = 'CT-0001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Opérateur inconnu', 'immoconnect_app',
 $q$UPDATE paiements SET operateur = 'PAYPAL'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Montant négatif', 'immoconnect_app',
 $q$UPDATE logements SET loyer_fcfa = -5000$q$)
UNION ALL SELECT pg_temp.doit_refuser('Deux reçus pour le même paiement', 'immoconnect_app',
 $q$INSERT INTO recus (paiement_id, type, numero, code_verification, chemin_pdf)
    SELECT paiement_id, type, 'Q-000002', 'VRF-0002', 'x.pdf' FROM recus$q$)
UNION ALL SELECT pg_temp.doit_refuser('Période mal écrite (mois 13)', 'immoconnect_app',
 $q$UPDATE echeances SET periode = '2027-13'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Statut d''échéance inconnu', 'immoconnect_app',
 $q$UPDATE echeances SET statut = 'PAYEE'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Code d''invitation mal écrit', 'immoconnect_app',
 $q$UPDATE codes_invitation SET code = 'ABC123'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Deux logements du même nom dans un bien', 'immoconnect_app',
 $q$INSERT INTO logements (bien_id, nom, loyer_fcfa, caution_mois) SELECT bien_id, nom, 50000, 1 FROM logements$q$)
UNION ALL SELECT pg_temp.doit_refuser('Deux comptes de réception actifs', 'immoconnect_app',
 $q$INSERT INTO comptes_reception (proprietaire_id, operateur, numero, titulaire, actif)
    SELECT proprietaire_id, 'WAVE', '0700000001', 'X', true FROM comptes_reception$q$)
UNION ALL SELECT pg_temp.doit_refuser('Pièce refusée sans motif', 'immoconnect_app',
 $q$INSERT INTO pieces_administratives (utilisateur_id, type_piece, chemin_fichier, statut)
    SELECT id, 'CNI', 'pieces/x.pdf', 'REFUSEE' FROM utilisateurs WHERE telephone = '0500000002'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Septième photo d''un bien', 'immoconnect_app',
 $q$INSERT INTO photos (bien_id, chemin_fichier, ordre) SELECT id, 'x.jpg', 7 FROM biens$q$)
UNION ALL SELECT pg_temp.doit_refuser('Accès à la base par un compte inconnu', 'pg_monitor',
 $q$SELECT count(*) FROM immoconnect.utilisateurs$q$)
UNION ALL SELECT pg_temp.doit_refuser('Lire les administrateurs (back-end des utilisateurs)', 'immoconnect_app',
 $q$SELECT count(*) FROM administration.administrateurs$q$)
UNION ALL SELECT pg_temp.doit_refuser('Créer un administrateur (back-end des utilisateurs)', 'immoconnect_app',
 $q$INSERT INTO administration.administrateurs (telephone, nom, prenom, mot_de_passe_hache) VALUES ('0100000006','A','B','h')$q$)
UNION ALL SELECT pg_temp.doit_refuser('Lire le journal d''administration (back-end des utilisateurs)', 'immoconnect_app',
 $q$SELECT count(*) FROM administration.journal_administration$q$)
UNION ALL SELECT pg_temp.doit_refuser('Se donner le badge « pièce examinée » (back-end des utilisateurs)', 'immoconnect_app',
 $q$UPDATE utilisateurs SET piece_examinee = true WHERE telephone = '0700000001'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Valider soi-même une pièce (back-end des utilisateurs)', 'immoconnect_app',
 $q$UPDATE pieces_administratives SET statut = 'VERIFIEE'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Changer le prix d''un plan (back-end des utilisateurs)', 'immoconnect_app',
 $q$UPDATE plans_abonnement SET prix_mensuel_fcfa = 0$q$)
UNION ALL SELECT pg_temp.doit_refuser('Changer un réglage (back-end des utilisateurs)', 'immoconnect_app',
 $q$UPDATE parametres_plateforme SET valeur = '99' WHERE cle = 'connexion_tentatives_max'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Valider un paiement (back-end Administrateur)', 'immoconnect_admin',
 $q$UPDATE paiements SET statut = 'VALIDE', valide_le = now()$q$)
UNION ALL SELECT pg_temp.doit_refuser('Changer un mot de passe d''utilisateur (back-end Administrateur)', 'immoconnect_admin',
 $q$UPDATE utilisateurs SET mot_de_passe_hache = 'x'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Supprimer un compte (back-end Administrateur)', 'immoconnect_admin',
 $q$DELETE FROM utilisateurs WHERE telephone = '0500000002'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Supprimer un administrateur (back-end Administrateur)', 'immoconnect_admin',
 $q$DELETE FROM administration.administrateurs$q$)
UNION ALL SELECT pg_temp.doit_refuser('Modifier le journal d''administration (back-end Administrateur)', 'immoconnect_admin',
 $q$UPDATE administration.journal_administration SET detail = 'x'$q$)
UNION ALL SELECT pg_temp.doit_refuser('Vider le journal d''administration (même postgres)', NULL,
 $q$DELETE FROM administration.journal_administration$q$)
UNION ALL SELECT pg_temp.doit_refuser('Message de litige sans auteur', NULL,
 $q$INSERT INTO messages_litige (litige_id, contenu) VALUES (1, 'x')$q$);

SELECT CASE WHEN mot_de_passe_hache LIKE '$2a$12$%' THEN 'OK  Mot de passe administrateur haché en BCrypt (jamais en clair)'
            ELSE 'ÉCHEC  hachage du mot de passe administrateur' END AS resultat
FROM administration.administrateurs ORDER BY id LIMIT 1;

ROLLBACK;
\echo 'Tests terminés : la transaction a été annulée, la base est restée intacte.'
