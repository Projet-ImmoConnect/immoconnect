\set ON_ERROR_STOP on
SET search_path = immoconnect;

\if :{?admin_telephone}
\else
\prompt 'Téléphone de l''administrateur (10 chiffres) : ' admin_telephone
\endif
\if :{?admin_prenom}
\else
\prompt 'Prénom de l''administrateur : ' admin_prenom
\endif
\if :{?admin_nom}
\else
\prompt 'Nom de l''administrateur : ' admin_nom
\endif
\if :{?admin_mot_de_passe}
\else
\echo 'Attention : le mot de passe que vous tapez ci-dessous reste visible à l''écran.'
\prompt 'Mot de passe de l''administrateur (10 caractères au moins) : ' admin_mot_de_passe
\endif

SET client_min_messages = warning;
CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;
RESET client_min_messages;

BEGIN;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM parametres_plateforme)
       OR EXISTS (SELECT 1 FROM administration.administrateurs) THEN
        RAISE EXCEPTION 'La base est déjà initialisée : rien n''a été modifié.';
    END IF;
END $$;

INSERT INTO parametres_plateforme (cle, valeur, description) VALUES
 ('code_invitation_validite_jours', '7',   'Validité d''un code d''invitation, en jours'),
 ('caution_mois_max',               '2',   'Caution maximale, en mois de loyer'),
 ('tableau_bord_actualisation_s',   '15',  'Actualisation du tableau de bord, en secondes'),
 ('code_otp_validite_minutes',      '5',   'Validité d''un code de vérification, en minutes'),
 ('code_otp_essais_max',            '3',   'Essais autorisés pour un code de vérification'),
 ('connexion_tentatives_max',       '5',   'Connexions échouées avant verrouillage du compte'),
 ('connexion_verrouillage_minutes', '15',  'Durée du verrouillage après trop d''échecs'),
 ('photos_max_par_bien',            '6',   'Nombre maximal de photos par bien'),
 ('photo_taille_max_mo',            '2',   'Taille maximale d''une photo, en mégaoctets'),
 ('reclamation_images_max',         '3',   'Nombre maximal de photos par réclamation'),
 ('message_longueur_max',           '1000','Longueur maximale d''un message, en caractères'),
 ('rappel_echeance_jours_avant',    '3',   'Rappel envoyé au locataire avant l''échéance, en jours'),
 ('paiement_mode',                  'SIMULE', 'Mode de la passerelle de paiement : SIMULE ou REEL'),
 ('devise',                         'XOF', 'Franc CFA (BCEAO)'),
 ('fuseau_horaire',                 'Africa/Abidjan', 'Heure affichée dans l''application');

INSERT INTO plans_abonnement (nom, biens_max, prix_mensuel_fcfa, duree_mois) VALUES
 ('Gratuit',  1,    0,     1),
 ('Standard', 5,    5000,  1),
 ('Pro',      NULL, 15000, 1);

SELECT set_config('immoconnect.init_telephone', :'admin_telephone', true) IS NOT NULL
   AND set_config('immoconnect.init_prenom',    :'admin_prenom', true) IS NOT NULL
   AND set_config('immoconnect.init_nom',       :'admin_nom', true) IS NOT NULL
   AND set_config('immoconnect.init_mdp',       :'admin_mot_de_passe', true) IS NOT NULL AS pret \gset
DO $$
DECLARE
    v_id  BIGINT;
    v_mdp TEXT := current_setting('immoconnect.init_mdp');
BEGIN
    IF EXISTS (SELECT 1 FROM administration.administrateurs) THEN
        RAISE EXCEPTION 'Un administrateur existe déjà : rien n''a été modifié.';
    END IF;
    IF length(v_mdp) < 10 THEN
        RAISE EXCEPTION 'Le mot de passe de l''administrateur doit contenir au moins 10 caractères.';
    END IF;
    INSERT INTO administration.administrateurs (telephone, mot_de_passe_hache, nom, prenom, doit_changer_mot_de_passe)
    VALUES (current_setting('immoconnect.init_telephone'),
            public.crypt(v_mdp, public.gen_salt('bf', 12)),
            current_setting('immoconnect.init_nom'),
            current_setting('immoconnect.init_prenom'),
            false)
    RETURNING id INTO v_id;
    INSERT INTO administration.journal_administration (administrateur_id, action, objet_type, objet_id, detail)
    VALUES (v_id, 'INITIALISATION', 'ADMINISTRATEUR', v_id,
            'Mise en service de la plateforme et création du premier administrateur');
END $$;
SELECT set_config('immoconnect.init_mdp', '', true) IS NOT NULL AS efface \gset

COMMIT;
\unset admin_mot_de_passe
\unset pret
\unset efface
\echo 'Étape 03 terminée : réglages, plans d''abonnement et premier administrateur créés.'
