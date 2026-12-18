\set ON_ERROR_STOP on
BEGIN;
CREATE SCHEMA immoconnect;
CREATE SCHEMA administration;
SET search_path = immoconnect;

CREATE TABLE immoconnect.utilisateurs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    telephone VARCHAR(20) NOT NULL UNIQUE
        CONSTRAINT utilisateurs_telephone_ck CHECK (telephone ~ '^[0-9]{10}$'),
    email VARCHAR(150)
        CONSTRAINT utilisateurs_email_ck CHECK (email ~ '^[^@\s]+@[^@\s]+\.[^@\s]+$'),
    mot_de_passe_hache VARCHAR(100) NOT NULL,
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    role VARCHAR(20) NOT NULL
        CONSTRAINT utilisateurs_role_ck CHECK (role IN ('PROPRIETAIRE', 'LOCATAIRE')),
    statut VARCHAR(20) NOT NULL DEFAULT 'CREE'
        CONSTRAINT utilisateurs_statut_ck CHECK (statut IN ('CREE', 'ACTIF', 'SUSPENDU', 'SUPPRIME')),
    piece_examinee BOOLEAN NOT NULL DEFAULT false,
    inscrit_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    derniere_connexion TIMESTAMPTZ,
    tentatives_echouees SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT utilisateurs_tentatives_echouees_ck CHECK (tentatives_echouees >= 0),
    verrouille_jusqu_a TIMESTAMPTZ,
    supprime_le TIMESTAMPTZ,
    CONSTRAINT utilisateurs_suppression_ck CHECK ((statut = 'SUPPRIME') = (supprime_le IS NOT NULL))
);
COMMENT ON TABLE immoconnect.utilisateurs IS 'Comptes des propriétaires et des locataires. Les administrateurs n’y sont jamais : ils ont leur propre compartiment (administration.administrateurs).';
COMMENT ON COLUMN immoconnect.utilisateurs.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.utilisateurs.telephone IS 'Numéro de téléphone, sert d’identifiant de connexion (Unique ; 10 chiffres)';
COMMENT ON COLUMN immoconnect.utilisateurs.email IS 'Adresse e-mail (facultative), autre identifiant possible (Unique s’il est renseigné)';
COMMENT ON COLUMN immoconnect.utilisateurs.mot_de_passe_hache IS 'Mot de passe (Haché avec BCrypt, jamais en clair)';
COMMENT ON COLUMN immoconnect.utilisateurs.nom IS 'Nom';
COMMENT ON COLUMN immoconnect.utilisateurs.prenom IS 'Prénom';
COMMENT ON COLUMN immoconnect.utilisateurs.role IS 'Rôle choisi à l’inscription (Valeurs : PROPRIETAIRE, LOCATAIRE)';
COMMENT ON COLUMN immoconnect.utilisateurs.statut IS 'État du compte (Valeurs : CREE, ACTIF, SUSPENDU, SUPPRIME ; par défaut CREE)';
COMMENT ON COLUMN immoconnect.utilisateurs.piece_examinee IS 'Badge « Pièce examinée par IMMOConnect » (Par défaut : faux ; seul le back-end Administrateur peut le changer)';
COMMENT ON COLUMN immoconnect.utilisateurs.inscrit_le IS 'Date et heure d’inscription (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.utilisateurs.derniere_connexion IS 'Dernière connexion réussie';
COMMENT ON COLUMN immoconnect.utilisateurs.tentatives_echouees IS 'Connexions échouées à la suite (Par défaut : 0)';
COMMENT ON COLUMN immoconnect.utilisateurs.verrouille_jusqu_a IS 'Fin du verrouillage après trop d’échecs';
COMMENT ON COLUMN immoconnect.utilisateurs.supprime_le IS 'Date de suppression du compte (suppression logique)';

CREATE TABLE immoconnect.preferences (
    utilisateur_id BIGINT PRIMARY KEY REFERENCES immoconnect.utilisateurs (id),
    langue VARCHAR(5) NOT NULL DEFAULT 'fr',
    alerte_loyers BOOLEAN NOT NULL DEFAULT true,
    alerte_messages BOOLEAN NOT NULL DEFAULT true,
    rappels_echeance BOOLEAN NOT NULL DEFAULT true,
    alerte_demandes BOOLEAN NOT NULL DEFAULT true
);
COMMENT ON TABLE immoconnect.preferences IS 'Réglages personnels de chaque utilisateur (écran Paramètres).';
COMMENT ON COLUMN immoconnect.preferences.utilisateur_id IS 'Utilisateur concerné (Clé primaire et clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.preferences.langue IS 'Langue de l’interface (Par défaut : fr)';
COMMENT ON COLUMN immoconnect.preferences.alerte_loyers IS 'Alertes de loyers payés ou en retard (Par défaut : vrai)';
COMMENT ON COLUMN immoconnect.preferences.alerte_messages IS 'Alertes de nouveaux messages (Par défaut : vrai)';
COMMENT ON COLUMN immoconnect.preferences.rappels_echeance IS 'Rappels avant échéance (locataire) (Par défaut : vrai)';
COMMENT ON COLUMN immoconnect.preferences.alerte_demandes IS 'Alertes de nouvelle demande de location (propriétaire) (Par défaut : vrai)';

CREATE TABLE immoconnect.codes_otp (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    objectif VARCHAR(20) NOT NULL
        CONSTRAINT codes_otp_objectif_ck CHECK (objectif IN ('INSCRIPTION', 'MOT_DE_PASSE')),
    code_hache VARCHAR(100) NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    expire_le TIMESTAMPTZ NOT NULL,
    essais SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT codes_otp_essais_ck CHECK (essais BETWEEN 0 AND 3),
    utilise BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT codes_otp_expiration_ck CHECK (expire_le > cree_le)
);
COMMENT ON TABLE immoconnect.codes_otp IS 'Codes de vérification simulés (inscription, mot de passe oublié).';
COMMENT ON COLUMN immoconnect.codes_otp.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.codes_otp.utilisateur_id IS 'Utilisateur concerné (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.codes_otp.objectif IS 'À quoi sert le code (Valeurs : INSCRIPTION, MOT_DE_PASSE)';
COMMENT ON COLUMN immoconnect.codes_otp.code_hache IS 'Code à 6 chiffres (Haché, jamais en clair)';
COMMENT ON COLUMN immoconnect.codes_otp.cree_le IS 'Création (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.codes_otp.expire_le IS 'Fin de validité (5 minutes après la création)';
COMMENT ON COLUMN immoconnect.codes_otp.essais IS 'Essais déjà faits (Par défaut : 0 ; 3 au plus)';
COMMENT ON COLUMN immoconnect.codes_otp.utilise IS 'Déjà utilisé (Par défaut : faux)';

CREATE TABLE immoconnect.notifications (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    type VARCHAR(40) NOT NULL,
    texte VARCHAR(255) NOT NULL,
    objet_type VARCHAR(30),
    objet_id BIGINT,
    lue BOOLEAN NOT NULL DEFAULT false,
    creee_le TIMESTAMPTZ NOT NULL DEFAULT now()
);
COMMENT ON TABLE immoconnect.notifications IS 'Centre de notifications de chaque utilisateur.';
COMMENT ON COLUMN immoconnect.notifications.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.notifications.utilisateur_id IS 'Destinataire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.notifications.type IS 'Sorte de notification (Ex. PAIEMENT_VALIDE, DEMANDE_LOCATION, MESSAGE, RAPPEL_ECHEANCE)';
COMMENT ON COLUMN immoconnect.notifications.texte IS 'Texte affiché';
COMMENT ON COLUMN immoconnect.notifications.objet_type IS 'Type d’objet lié (CONTRAT, PAIEMENT...)';
COMMENT ON COLUMN immoconnect.notifications.objet_id IS 'Identifiant de l’objet lié';
COMMENT ON COLUMN immoconnect.notifications.lue IS 'Déjà lue (Par défaut : faux)';
COMMENT ON COLUMN immoconnect.notifications.creee_le IS 'Date (Par défaut : maintenant)';

CREATE TABLE immoconnect.journal_activite (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_heure TIMESTAMPTZ NOT NULL DEFAULT now(),
    utilisateur_id BIGINT REFERENCES immoconnect.utilisateurs (id),
    role VARCHAR(20),
    action VARCHAR(50) NOT NULL,
    objet_type VARCHAR(30),
    objet_id BIGINT,
    detail VARCHAR(255)
);
COMMENT ON TABLE immoconnect.journal_activite IS 'Trace de toutes les actions importantes. On ne fait qu’ajouter des lignes : jamais de modification ni de suppression. C’est lui qui permet au tableau de bord de garder tout l’historique.';
COMMENT ON COLUMN immoconnect.journal_activite.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.journal_activite.date_heure IS 'Moment de l’action (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.journal_activite.utilisateur_id IS 'Auteur (vide pour une tâche automatique) (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.journal_activite.role IS 'Rôle de l’auteur';
COMMENT ON COLUMN immoconnect.journal_activite.action IS 'Action faite (Ex. INSCRIPTION, BIEN_PUBLIE, PAIEMENT_VALIDE)';
COMMENT ON COLUMN immoconnect.journal_activite.objet_type IS 'Type d’objet concerné';
COMMENT ON COLUMN immoconnect.journal_activite.objet_id IS 'Identifiant de l’objet';
COMMENT ON COLUMN immoconnect.journal_activite.detail IS 'Détail court (Jamais de mot de passe, de code ni de contenu de message)';

CREATE TABLE immoconnect.biens (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    proprietaire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    type VARCHAR(30) NOT NULL
        CONSTRAINT biens_type_ck CHECK (type IN ('IMMEUBLE', 'CITE', 'VILLA_MAISON', 'APPARTEMENT', 'STUDIO', 'CHAMBRE', 'BOUTIQUE_BUREAU', 'MAGASIN_ENTREPOT')),
    nom VARCHAR(100) NOT NULL,
    description TEXT,
    nombre_niveaux SMALLINT
        CONSTRAINT biens_nombre_niveaux_ck CHECK (nombre_niveaux > 0),
    commune VARCHAR(60) NOT NULL,
    quartier VARCHAR(80),
    rue_repere VARCHAR(150),
    precisions VARCHAR(255),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON'
        CONSTRAINT biens_statut_ck CHECK (statut IN ('BROUILLON', 'PUBLIE', 'RETIRE')),
    propriete_examinee BOOLEAN NOT NULL DEFAULT false,
    cree_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    publie_le TIMESTAMPTZ
);
COMMENT ON TABLE immoconnect.biens IS 'Les propriétés publiées par les propriétaires.';
COMMENT ON COLUMN immoconnect.biens.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.biens.proprietaire_id IS 'Propriétaire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.biens.type IS 'Type de bien (Valeurs : IMMEUBLE, CITE, VILLA_MAISON, APPARTEMENT, STUDIO, CHAMBRE, BOUTIQUE_BUREAU, MAGASIN_ENTREPOT)';
COMMENT ON COLUMN immoconnect.biens.nom IS 'Nom donné par le propriétaire (Immeuble Yopougon)';
COMMENT ON COLUMN immoconnect.biens.description IS 'Description';
COMMENT ON COLUMN immoconnect.biens.nombre_niveaux IS 'Étages (immeuble)';
COMMENT ON COLUMN immoconnect.biens.commune IS 'Commune';
COMMENT ON COLUMN immoconnect.biens.quartier IS 'Quartier';
COMMENT ON COLUMN immoconnect.biens.rue_repere IS 'Rue ou repère';
COMMENT ON COLUMN immoconnect.biens.precisions IS 'Précisions pour trouver le bien';
COMMENT ON COLUMN immoconnect.biens.statut IS 'Statut (Valeurs : BROUILLON, PUBLIE, RETIRE ; par défaut BROUILLON)';
COMMENT ON COLUMN immoconnect.biens.propriete_examinee IS 'Mention « Propriété examinée » (Par défaut : faux)';
COMMENT ON COLUMN immoconnect.biens.cree_le IS 'Création (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.biens.publie_le IS 'Date de publication';

CREATE TABLE administration.administrateurs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    telephone VARCHAR(20) NOT NULL UNIQUE
        CONSTRAINT administrateurs_telephone_ck CHECK (telephone ~ '^[0-9]{10}$'),
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    mot_de_passe_hache VARCHAR(100) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF'
        CONSTRAINT administrateurs_statut_ck CHECK (statut IN ('ACTIF', 'SUSPENDU')),
    doit_changer_mot_de_passe BOOLEAN NOT NULL DEFAULT true,
    cree_par BIGINT REFERENCES administration.administrateurs (id),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    derniere_connexion TIMESTAMPTZ,
    tentatives_echouees SMALLINT NOT NULL DEFAULT 0
        CONSTRAINT administrateurs_tentatives_echouees_ck CHECK (tentatives_echouees >= 0),
    verrouille_jusqu_a TIMESTAMPTZ
);
COMMENT ON TABLE administration.administrateurs IS 'Comptes de l’équipe d’administration. Compartiment séparé : le back-end des propriétaires et des locataires n’y a aucun accès. Le premier administrateur est créé à l’installation ; les suivants sont créés par un administrateur depuis l’application Administrateur.';
COMMENT ON COLUMN administration.administrateurs.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN administration.administrateurs.telephone IS 'Numéro de téléphone, sert d’identifiant de connexion (Unique ; 10 chiffres)';
COMMENT ON COLUMN administration.administrateurs.nom IS 'Nom';
COMMENT ON COLUMN administration.administrateurs.prenom IS 'Prénom';
COMMENT ON COLUMN administration.administrateurs.mot_de_passe_hache IS 'Mot de passe (Haché avec BCrypt, jamais en clair)';
COMMENT ON COLUMN administration.administrateurs.statut IS 'État du compte (Valeurs : ACTIF, SUSPENDU ; par défaut ACTIF)';
COMMENT ON COLUMN administration.administrateurs.doit_changer_mot_de_passe IS 'Mot de passe provisoire à changer à la prochaine connexion (Par défaut : vrai)';
COMMENT ON COLUMN administration.administrateurs.cree_par IS 'Administrateur qui a créé ce compte (vide pour le premier) (Clé étrangère vers administrateurs)';
COMMENT ON COLUMN administration.administrateurs.cree_le IS 'Date de création (Par défaut : maintenant)';
COMMENT ON COLUMN administration.administrateurs.derniere_connexion IS 'Dernière connexion réussie';
COMMENT ON COLUMN administration.administrateurs.tentatives_echouees IS 'Connexions échouées à la suite (Par défaut : 0)';
COMMENT ON COLUMN administration.administrateurs.verrouille_jusqu_a IS 'Fin du verrouillage après trop d’échecs';

CREATE TABLE immoconnect.pieces_administratives (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    bien_id BIGINT REFERENCES immoconnect.biens (id),
    type_piece VARCHAR(30) NOT NULL
        CONSTRAINT pieces_administrativ_type_piece_ck CHECK (type_piece IN ('CNI', 'PASSEPORT', 'ADU', 'ACD', 'TITRE_FONCIER', 'JUSTIFICATIF_DOMICILE', 'BULLETIN_SALAIRE')),
    numero_piece VARCHAR(50),
    date_expiration DATE,
    chemin_fichier VARCHAR(255) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'DEPOSEE'
        CONSTRAINT pieces_administrativ_statut_ck CHECK (statut IN ('DEPOSEE', 'EN_VERIFICATION', 'VERIFIEE', 'REFUSEE')),
    motif_refus VARCHAR(255),
    verifiee_par BIGINT REFERENCES administration.administrateurs (id),
    verifiee_le TIMESTAMPTZ,
    deposee_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT pieces_numero_uk UNIQUE (type_piece, numero_piece),
    CONSTRAINT pieces_motif_refus_ck CHECK (statut <> 'REFUSEE' OR motif_refus IS NOT NULL)
);
COMMENT ON TABLE immoconnect.pieces_administratives IS 'Pièces facultatives déposées par les utilisateurs et vérifiées par l’Administrateur.';
COMMENT ON COLUMN immoconnect.pieces_administratives.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.pieces_administratives.utilisateur_id IS 'Déposant (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.pieces_administratives.bien_id IS 'Bien concerné (titre de propriété) (Clé étrangère vers biens)';
COMMENT ON COLUMN immoconnect.pieces_administratives.type_piece IS 'Sorte de pièce (Valeurs : CNI, PASSEPORT, ADU, ACD, TITRE_FONCIER, JUSTIFICATIF_DOMICILE, BULLETIN_SALAIRE)';
COMMENT ON COLUMN immoconnect.pieces_administratives.numero_piece IS 'Numéro inscrit sur la pièce (Unique pour un même type)';
COMMENT ON COLUMN immoconnect.pieces_administratives.date_expiration IS 'Fin de validité';
COMMENT ON COLUMN immoconnect.pieces_administratives.chemin_fichier IS 'Emplacement du fichier (Dossier sécurisé, hors dossier public)';
COMMENT ON COLUMN immoconnect.pieces_administratives.statut IS 'Statut (Valeurs : DEPOSEE, EN_VERIFICATION, VERIFIEE, REFUSEE ; par défaut DEPOSEE)';
COMMENT ON COLUMN immoconnect.pieces_administratives.motif_refus IS 'Raison du refus (Obligatoire si REFUSEE)';
COMMENT ON COLUMN immoconnect.pieces_administratives.verifiee_par IS 'Administrateur qui a décidé (Clé étrangère vers administrateurs)';
COMMENT ON COLUMN immoconnect.pieces_administratives.verifiee_le IS 'Date de la décision';
COMMENT ON COLUMN immoconnect.pieces_administratives.deposee_le IS 'Date de dépôt (Par défaut : maintenant)';

CREATE TABLE immoconnect.parametres_plateforme (
    cle VARCHAR(50) PRIMARY KEY,
    valeur VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    modifie_le TIMESTAMPTZ NOT NULL DEFAULT now()
);
COMMENT ON TABLE immoconnect.parametres_plateforme IS 'Réglages généraux modifiables par l’Administrateur (écran Paramètres). Remplie à la création de la base avec les valeurs de départ.';
COMMENT ON COLUMN immoconnect.parametres_plateforme.cle IS 'Nom du réglage (Clé primaire)';
COMMENT ON COLUMN immoconnect.parametres_plateforme.valeur IS 'Valeur';
COMMENT ON COLUMN immoconnect.parametres_plateforme.description IS 'Explication';
COMMENT ON COLUMN immoconnect.parametres_plateforme.modifie_le IS 'Dernière modification (Par défaut : maintenant)';

CREATE TABLE immoconnect.logements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bien_id BIGINT NOT NULL REFERENCES immoconnect.biens (id),
    nom VARCHAR(50) NOT NULL,
    etage VARCHAR(20),
    nombre_pieces SMALLINT
        CONSTRAINT logements_nombre_pieces_ck CHECK (nombre_pieces > 0),
    surface_m2 NUMERIC(7,2)
        CONSTRAINT logements_surface_m2_ck CHECK (surface_m2 > 0),
    meuble BOOLEAN NOT NULL DEFAULT false,
    loyer_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT logements_loyer_fcfa_ck CHECK (loyer_fcfa > 0),
    charges_fcfa NUMERIC(12,0) NOT NULL DEFAULT 0
        CONSTRAINT logements_charges_fcfa_ck CHECK (charges_fcfa >= 0),
    caution_mois SMALLINT NOT NULL
        CONSTRAINT logements_caution_mois_ck CHECK (caution_mois BETWEEN 0 AND 2),
    statut VARCHAR(20) NOT NULL DEFAULT 'LIBRE'
        CONSTRAINT logements_statut_ck CHECK (statut IN ('LIBRE', 'OCCUPE')),
    CONSTRAINT logements_nom_uk UNIQUE (bien_id, nom)
);
COMMENT ON TABLE immoconnect.logements IS 'Les unités qu’on peut louer : appartement d’un immeuble, villa d’une cité, ou le bien entier.';
COMMENT ON COLUMN immoconnect.logements.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.logements.bien_id IS 'Bien qui contient le logement (Clé étrangère vers biens)';
COMMENT ON COLUMN immoconnect.logements.nom IS 'Apt 1A, Villa 3... (Unique dans un même bien)';
COMMENT ON COLUMN immoconnect.logements.etage IS 'Étage';
COMMENT ON COLUMN immoconnect.logements.nombre_pieces IS 'Nombre de pièces';
COMMENT ON COLUMN immoconnect.logements.surface_m2 IS 'Surface en m²';
COMMENT ON COLUMN immoconnect.logements.meuble IS 'Loué meublé (Par défaut : faux)';
COMMENT ON COLUMN immoconnect.logements.loyer_fcfa IS 'Loyer mensuel (Supérieur à 0)';
COMMENT ON COLUMN immoconnect.logements.charges_fcfa IS 'Charges mensuelles (Par défaut : 0)';
COMMENT ON COLUMN immoconnect.logements.caution_mois IS 'Caution en mois de loyer (Entre 0 et 2 (réglage de la plateforme))';
COMMENT ON COLUMN immoconnect.logements.statut IS 'Statut (Valeurs : LIBRE, OCCUPE ; par défaut LIBRE)';

CREATE TABLE immoconnect.photos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bien_id BIGINT NOT NULL REFERENCES immoconnect.biens (id),
    logement_id BIGINT REFERENCES immoconnect.logements (id),
    chemin_fichier VARCHAR(255) NOT NULL,
    ordre SMALLINT NOT NULL
        CONSTRAINT photos_ordre_ck CHECK (ordre BETWEEN 1 AND 6),
    ajoutee_le TIMESTAMPTZ NOT NULL DEFAULT now()
);
COMMENT ON TABLE immoconnect.photos IS 'Photos d’un bien ou d’un logement (6 au plus, 2 Mo chacune).';
COMMENT ON COLUMN immoconnect.photos.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.photos.bien_id IS 'Bien (Clé étrangère vers biens)';
COMMENT ON COLUMN immoconnect.photos.logement_id IS 'Logement (facultatif) (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.photos.chemin_fichier IS 'Emplacement du fichier';
COMMENT ON COLUMN immoconnect.photos.ordre IS 'Position (Entre 1 et 6 ; la 1re est la photo principale)';
COMMENT ON COLUMN immoconnect.photos.ajoutee_le IS 'Date (Par défaut : maintenant)';

CREATE TABLE immoconnect.codes_invitation (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(11) NOT NULL UNIQUE
        CONSTRAINT codes_invitation_code_ck CHECK (code ~ '^[A-Z0-9]{3}-[A-Z0-9]{3}-[A-Z0-9]{3}$'),
    logement_id BIGINT NOT NULL REFERENCES immoconnect.logements (id),
    cree_par BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    destinataire_prevu VARCHAR(120),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    expire_le TIMESTAMPTZ NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'CREE'
        CONSTRAINT codes_invitation_statut_ck CHECK (statut IN ('CREE', 'UTILISE', 'CONFIRME', 'EXPIRE', 'ANNULE', 'REFUSE')),
    utilise_par BIGINT REFERENCES immoconnect.utilisateurs (id),
    utilise_le TIMESTAMPTZ,
    confirme_le TIMESTAMPTZ
);
COMMENT ON TABLE immoconnect.codes_invitation IS 'Codes envoyés par le propriétaire pour rattacher un locataire à un logement précis.';
COMMENT ON COLUMN immoconnect.codes_invitation.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.codes_invitation.code IS 'Code à donner au locataire (Unique ; forme K7M-4Q9-2XA)';
COMMENT ON COLUMN immoconnect.codes_invitation.logement_id IS 'Logement concerné (donc le bien) (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.codes_invitation.cree_par IS 'Propriétaire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.codes_invitation.destinataire_prevu IS 'Nom ou téléphone de la personne prévue';
COMMENT ON COLUMN immoconnect.codes_invitation.cree_le IS 'Création (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.codes_invitation.expire_le IS 'Fin de validité (7 jours après la création (réglage))';
COMMENT ON COLUMN immoconnect.codes_invitation.statut IS 'Statut (Valeurs : CREE, UTILISE, CONFIRME, EXPIRE, ANNULE, REFUSE ; par défaut CREE)';
COMMENT ON COLUMN immoconnect.codes_invitation.utilise_par IS 'Locataire qui a utilisé le code (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.codes_invitation.utilise_le IS 'Date d’utilisation';
COMMENT ON COLUMN immoconnect.codes_invitation.confirme_le IS 'Date de confirmation par le propriétaire';

CREATE TABLE immoconnect.contrats (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero VARCHAR(12) NOT NULL UNIQUE
        CONSTRAINT contrats_numero_ck CHECK (numero ~ '^CT-[0-9]{4,}$'),
    logement_id BIGINT NOT NULL REFERENCES immoconnect.logements (id),
    locataire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    code_invitation_id BIGINT REFERENCES immoconnect.codes_invitation (id),
    debut DATE NOT NULL,
    duree_mois SMALLINT NOT NULL
        CONSTRAINT contrats_duree_mois_ck CHECK (duree_mois > 0),
    loyer_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT contrats_loyer_fcfa_ck CHECK (loyer_fcfa > 0),
    charges_fcfa NUMERIC(12,0) NOT NULL DEFAULT 0
        CONSTRAINT contrats_charges_fcfa_ck CHECK (charges_fcfa >= 0),
    jour_echeance SMALLINT NOT NULL
        CONSTRAINT contrats_jour_echeance_ck CHECK (jour_echeance BETWEEN 1 AND 28),
    caution_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT contrats_caution_fcfa_ck CHECK (caution_fcfa >= 0)
        CONSTRAINT contrats_caution_fcfa_ck1 CHECK (caution_fcfa >= 0),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON'
        CONSTRAINT contrats_statut_ck CHECK (statut IN ('BROUILLON', 'PROPOSE', 'ACCEPTE', 'TERMINE', 'REFUSE', 'RESILIE')),
    propose_le TIMESTAMPTZ,
    accepte_le TIMESTAMPTZ,
    resilie_le TIMESTAMPTZ,
    chemin_pdf VARCHAR(255),
    CONSTRAINT contrats_caution_max_ck CHECK (caution_fcfa <= 2 * loyer_fcfa)
);
COMMENT ON TABLE immoconnect.contrats IS 'Contrats de bail entre un propriétaire et un locataire pour un logement.';
COMMENT ON COLUMN immoconnect.contrats.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.contrats.numero IS 'Numéro du contrat (Unique ; forme CT-0042)';
COMMENT ON COLUMN immoconnect.contrats.logement_id IS 'Logement loué (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.contrats.locataire_id IS 'Locataire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.contrats.code_invitation_id IS 'Code qui a permis le rattachement (Clé étrangère vers codes_invitation)';
COMMENT ON COLUMN immoconnect.contrats.debut IS 'Date de début';
COMMENT ON COLUMN immoconnect.contrats.duree_mois IS 'Durée (Supérieur à 0)';
COMMENT ON COLUMN immoconnect.contrats.loyer_fcfa IS 'Loyer mensuel (Supérieur à 0)';
COMMENT ON COLUMN immoconnect.contrats.charges_fcfa IS 'Charges mensuelles (Par défaut : 0)';
COMMENT ON COLUMN immoconnect.contrats.jour_echeance IS 'Jour du mois où le loyer est dû (Entre 1 et 28)';
COMMENT ON COLUMN immoconnect.contrats.caution_fcfa IS 'Montant de la caution (2 mois de loyer au plus)';
COMMENT ON COLUMN immoconnect.contrats.statut IS 'Statut (Valeurs : BROUILLON, PROPOSE, ACCEPTE, TERMINE, REFUSE, RESILIE ; par défaut BROUILLON)';
COMMENT ON COLUMN immoconnect.contrats.propose_le IS 'Envoi au locataire';
COMMENT ON COLUMN immoconnect.contrats.accepte_le IS 'Acceptation par le locataire';
COMMENT ON COLUMN immoconnect.contrats.resilie_le IS 'Résiliation';
COMMENT ON COLUMN immoconnect.contrats.chemin_pdf IS 'Contrat en PDF';

CREATE TABLE immoconnect.echeances (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contrat_id BIGINT NOT NULL REFERENCES immoconnect.contrats (id),
    periode CHAR(7) NOT NULL
        CONSTRAINT echeances_periode_ck CHECK (periode ~ '^[0-9]{4}-(0[1-9]|1[0-2])$'),
    montant_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT echeances_montant_fcfa_ck CHECK (montant_fcfa >= 0)
        CONSTRAINT echeances_montant_fcfa_ck1 CHECK (montant_fcfa > 0),
    date_limite DATE NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'A_VENIR'
        CONSTRAINT echeances_statut_ck CHECK (statut IN ('A_VENIR', 'A_PAYER', 'PAYE', 'EN_RETARD')),
    CONSTRAINT echeances_periode_uk UNIQUE (contrat_id, periode)
);
COMMENT ON TABLE immoconnect.echeances IS 'Un loyer à payer par mois, créé automatiquement à partir du contrat.';
COMMENT ON COLUMN immoconnect.echeances.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.echeances.contrat_id IS 'Contrat (Clé étrangère vers contrats)';
COMMENT ON COLUMN immoconnect.echeances.periode IS 'Mois concerné (Forme AAAA-MM ; unique pour un même contrat)';
COMMENT ON COLUMN immoconnect.echeances.montant_fcfa IS 'Montant dû (Loyer + charges)';
COMMENT ON COLUMN immoconnect.echeances.date_limite IS 'Date limite de paiement';
COMMENT ON COLUMN immoconnect.echeances.statut IS 'Statut (Valeurs : A_VENIR, A_PAYER, PAYE, EN_RETARD ; par défaut A_VENIR)';

CREATE TABLE immoconnect.paiements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference VARCHAR(20) NOT NULL UNIQUE
        CONSTRAINT paiements_reference_ck CHECK (reference ~ '^PAY-[0-9]{6,}$'),
    contrat_id BIGINT NOT NULL REFERENCES immoconnect.contrats (id),
    echeance_id BIGINT REFERENCES immoconnect.echeances (id),
    type VARCHAR(10) NOT NULL
        CONSTRAINT paiements_type_ck CHECK (type IN ('LOYER', 'CAUTION')),
    montant_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT paiements_montant_fcfa_ck CHECK (montant_fcfa > 0),
    operateur VARCHAR(20) NOT NULL
        CONSTRAINT paiements_operateur_ck CHECK (operateur IN ('ORANGE_MONEY', 'MTN_MOMO', 'MOOV_MONEY', 'WAVE')),
    numero_payeur VARCHAR(20) NOT NULL
        CONSTRAINT paiements_numero_payeur_ck CHECK (numero_payeur ~ '^[0-9]{10}$'),
    nom_payeur VARCHAR(160) NOT NULL,
    reference_operateur VARCHAR(40),
    simule BOOLEAN NOT NULL DEFAULT true,
    statut VARCHAR(20) NOT NULL DEFAULT 'INITIE'
        CONSTRAINT paiements_statut_ck CHECK (statut IN ('INITIE', 'VALIDE', 'ECHOUE')),
    initie_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    valide_le TIMESTAMPTZ,
    CONSTRAINT paiements_type_echeance_ck CHECK ((type = 'LOYER' AND echeance_id IS NOT NULL) OR (type = 'CAUTION' AND echeance_id IS NULL)),
    CONSTRAINT paiements_validation_ck CHECK (statut <> 'VALIDE' OR valide_le IS NOT NULL)
);
COMMENT ON TABLE immoconnect.paiements IS 'Paiements des loyers et des cautions (Mobile Money simulé). Jamais supprimés.';
COMMENT ON COLUMN immoconnect.paiements.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.paiements.reference IS 'Référence IMMOConnect (Unique ; forme PAY-000482)';
COMMENT ON COLUMN immoconnect.paiements.contrat_id IS 'Contrat (Clé étrangère vers contrats)';
COMMENT ON COLUMN immoconnect.paiements.echeance_id IS 'Échéance réglée (vide pour une caution) (Clé étrangère vers echeances)';
COMMENT ON COLUMN immoconnect.paiements.type IS 'Ce qui est payé (Valeurs : LOYER, CAUTION)';
COMMENT ON COLUMN immoconnect.paiements.montant_fcfa IS 'Montant payé (Supérieur à 0)';
COMMENT ON COLUMN immoconnect.paiements.operateur IS 'Opérateur de mobile money (Valeurs : ORANGE_MONEY, MTN_MOMO, MOOV_MONEY, WAVE)';
COMMENT ON COLUMN immoconnect.paiements.numero_payeur IS 'Numéro qui a payé (10 chiffres)';
COMMENT ON COLUMN immoconnect.paiements.nom_payeur IS 'Nom de la personne qui a payé';
COMMENT ON COLUMN immoconnect.paiements.reference_operateur IS 'Référence donnée par l’opérateur';
COMMENT ON COLUMN immoconnect.paiements.simule IS 'Paiement simulé (Par défaut : vrai)';
COMMENT ON COLUMN immoconnect.paiements.statut IS 'Statut (Valeurs : INITIE, VALIDE, ECHOUE ; par défaut INITIE)';
COMMENT ON COLUMN immoconnect.paiements.initie_le IS 'Début du paiement (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.paiements.valide_le IS 'Validation';

CREATE TABLE immoconnect.recus (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    paiement_id BIGINT NOT NULL UNIQUE REFERENCES immoconnect.paiements (id),
    type VARCHAR(20) NOT NULL
        CONSTRAINT recus_type_ck CHECK (type IN ('QUITTANCE_LOYER', 'RECU_CAUTION')),
    numero VARCHAR(20) NOT NULL UNIQUE,
    code_verification VARCHAR(20) NOT NULL UNIQUE,
    chemin_pdf VARCHAR(255) NOT NULL,
    genere_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    telechargements INTEGER NOT NULL DEFAULT 0
        CONSTRAINT recus_telechargements_ck CHECK (telechargements >= 0)
);
COMMENT ON TABLE immoconnect.recus IS 'Reçus PDF générés après chaque paiement validé (quittance de loyer ou reçu de caution). Jamais modifiés.';
COMMENT ON COLUMN immoconnect.recus.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.recus.paiement_id IS 'Paiement (Clé étrangère vers paiements ; unique)';
COMMENT ON COLUMN immoconnect.recus.type IS 'Sorte de reçu (Valeurs : QUITTANCE_LOYER, RECU_CAUTION)';
COMMENT ON COLUMN immoconnect.recus.numero IS 'Numéro du reçu (Unique)';
COMMENT ON COLUMN immoconnect.recus.code_verification IS 'Code pour vérifier le reçu (Unique)';
COMMENT ON COLUMN immoconnect.recus.chemin_pdf IS 'Fichier PDF';
COMMENT ON COLUMN immoconnect.recus.genere_le IS 'Date de génération (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.recus.telechargements IS 'Nombre de téléchargements (Par défaut : 0)';

CREATE TABLE immoconnect.comptes_reception (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    proprietaire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    operateur VARCHAR(20) NOT NULL
        CONSTRAINT comptes_reception_operateur_ck CHECK (operateur IN ('ORANGE_MONEY', 'MTN_MOMO', 'MOOV_MONEY', 'WAVE')),
    numero VARCHAR(20) NOT NULL
        CONSTRAINT comptes_reception_numero_ck CHECK (numero ~ '^[0-9]{10}$'),
    titulaire VARCHAR(160) NOT NULL,
    actif BOOLEAN NOT NULL,
    enregistre_le TIMESTAMPTZ NOT NULL DEFAULT now()
);
COMMENT ON TABLE immoconnect.comptes_reception IS 'Compte Mobile Money où le propriétaire reçoit ses loyers.';
COMMENT ON COLUMN immoconnect.comptes_reception.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.comptes_reception.proprietaire_id IS 'Propriétaire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.comptes_reception.operateur IS 'Opérateur (Valeurs : ORANGE_MONEY, MTN_MOMO, MOOV_MONEY, WAVE)';
COMMENT ON COLUMN immoconnect.comptes_reception.numero IS 'Numéro du compte (10 chiffres)';
COMMENT ON COLUMN immoconnect.comptes_reception.titulaire IS 'Titulaire du compte';
COMMENT ON COLUMN immoconnect.comptes_reception.actif IS 'Compte utilisé (Un seul compte actif par propriétaire)';
COMMENT ON COLUMN immoconnect.comptes_reception.enregistre_le IS 'Date (Par défaut : maintenant)';

CREATE TABLE immoconnect.conversations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    logement_id BIGINT NOT NULL REFERENCES immoconnect.logements (id),
    proprietaire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    locataire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    creee_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT conversations_uk UNIQUE (logement_id, locataire_id)
);
COMMENT ON TABLE immoconnect.conversations IS 'Une conversation par logement entre le propriétaire et son locataire.';
COMMENT ON COLUMN immoconnect.conversations.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.conversations.logement_id IS 'Logement (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.conversations.proprietaire_id IS 'Propriétaire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.conversations.locataire_id IS 'Locataire ; unique avec le logement (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.conversations.creee_le IS 'Date (Par défaut : maintenant)';

CREATE TABLE immoconnect.messages (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES immoconnect.conversations (id),
    expediteur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    contenu TEXT NOT NULL
        CONSTRAINT messages_contenu_ck CHECK (length(contenu) > 0),
    envoye_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    lu_le TIMESTAMPTZ
);
COMMENT ON TABLE immoconnect.messages IS 'Messages des conversations. Ni modifiés ni supprimés.';
COMMENT ON COLUMN immoconnect.messages.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.messages.conversation_id IS 'Conversation (Clé étrangère vers conversations)';
COMMENT ON COLUMN immoconnect.messages.expediteur_id IS 'Auteur (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.messages.contenu IS 'Texte du message (1 000 caractères au plus ; chiffré dans la base)';
COMMENT ON COLUMN immoconnect.messages.envoye_le IS 'Envoi (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.messages.lu_le IS 'Lecture';

CREATE TABLE immoconnect.reclamations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    logement_id BIGINT NOT NULL REFERENCES immoconnect.logements (id),
    auteur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    categorie VARCHAR(30) NOT NULL
        CONSTRAINT reclamations_categorie_ck CHECK (categorie IN ('PANNE_REPARATION', 'EAU_ELECTRICITE', 'SECURITE', 'VOISINAGE', 'AUTRE')),
    objet VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    urgente BOOLEAN NOT NULL DEFAULT false,
    statut VARCHAR(20) NOT NULL DEFAULT 'ENVOYEE'
        CONSTRAINT reclamations_statut_ck CHECK (statut IN ('ENVOYEE', 'VUE', 'EN_COURS', 'RESOLUE', 'CLOTUREE', 'ROUVERTE', 'EN_LITIGE')),
    creee_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    mise_a_jour_le TIMESTAMPTZ NOT NULL DEFAULT now()
);
COMMENT ON TABLE immoconnect.reclamations IS 'Problèmes signalés par le locataire sur son logement.';
COMMENT ON COLUMN immoconnect.reclamations.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.reclamations.logement_id IS 'Logement (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.reclamations.auteur_id IS 'Locataire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.reclamations.categorie IS 'Motif (Valeurs : PANNE_REPARATION, EAU_ELECTRICITE, SECURITE, VOISINAGE, AUTRE)';
COMMENT ON COLUMN immoconnect.reclamations.objet IS 'Objet';
COMMENT ON COLUMN immoconnect.reclamations.description IS 'Description';
COMMENT ON COLUMN immoconnect.reclamations.urgente IS 'Mise en évidence (Par défaut : faux)';
COMMENT ON COLUMN immoconnect.reclamations.statut IS 'Statut (Valeurs : ENVOYEE, VUE, EN_COURS, RESOLUE, CLOTUREE, ROUVERTE, EN_LITIGE ; par défaut ENVOYEE)';
COMMENT ON COLUMN immoconnect.reclamations.creee_le IS 'Création (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.reclamations.mise_a_jour_le IS 'Dernier changement (Par défaut : maintenant)';

CREATE TABLE immoconnect.reclamation_images (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reclamation_id BIGINT NOT NULL REFERENCES immoconnect.reclamations (id),
    chemin_fichier VARCHAR(255) NOT NULL,
    ordre SMALLINT NOT NULL
        CONSTRAINT reclamation_images_ordre_ck CHECK (ordre BETWEEN 1 AND 3),
    CONSTRAINT reclamation_images_ordre_uk UNIQUE (reclamation_id, ordre)
);
COMMENT ON TABLE immoconnect.reclamation_images IS 'Photos jointes à une réclamation (3 au plus).';
COMMENT ON COLUMN immoconnect.reclamation_images.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.reclamation_images.reclamation_id IS 'Réclamation (Clé étrangère vers reclamations)';
COMMENT ON COLUMN immoconnect.reclamation_images.chemin_fichier IS 'Fichier';
COMMENT ON COLUMN immoconnect.reclamation_images.ordre IS 'Position (Entre 1 et 3)';

CREATE TABLE immoconnect.litiges (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference VARCHAR(12) NOT NULL UNIQUE
        CONSTRAINT litiges_reference_ck CHECK (reference ~ '^LIT-[0-9]{4,}$'),
    reclamation_id BIGINT UNIQUE REFERENCES immoconnect.reclamations (id),
    logement_id BIGINT NOT NULL REFERENCES immoconnect.logements (id),
    ouvert_par BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    motif VARCHAR(160) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'OUVERT'
        CONSTRAINT litiges_statut_ck CHECK (statut IN ('OUVERT', 'EN_MEDIATION', 'RESOLU_AMIABLE', 'CLOS', 'SANS_ACCORD')),
    notes TEXT,
    ouvert_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    clos_le TIMESTAMPTZ
);
COMMENT ON TABLE immoconnect.litiges IS 'Réclamations non résolues, suivies par l’équipe IMMOConnect.';
COMMENT ON COLUMN immoconnect.litiges.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.litiges.reference IS 'Référence (Unique ; forme LIT-0007)';
COMMENT ON COLUMN immoconnect.litiges.reclamation_id IS 'Réclamation d’origine ; unique (Clé étrangère vers reclamations)';
COMMENT ON COLUMN immoconnect.litiges.logement_id IS 'Logement (Clé étrangère vers logements)';
COMMENT ON COLUMN immoconnect.litiges.ouvert_par IS 'Qui a ouvert le litige (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.litiges.motif IS 'Motif';
COMMENT ON COLUMN immoconnect.litiges.statut IS 'Statut (Valeurs : OUVERT, EN_MEDIATION, RESOLU_AMIABLE, CLOS, SANS_ACCORD ; par défaut OUVERT)';
COMMENT ON COLUMN immoconnect.litiges.notes IS 'Notes de l’Administrateur';
COMMENT ON COLUMN immoconnect.litiges.ouvert_le IS 'Ouverture (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.litiges.clos_le IS 'Clôture';

CREATE TABLE immoconnect.messages_litige (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    litige_id BIGINT NOT NULL REFERENCES immoconnect.litiges (id),
    auteur_id BIGINT REFERENCES immoconnect.utilisateurs (id),
    administrateur_id BIGINT REFERENCES administration.administrateurs (id),
    contenu TEXT NOT NULL,
    envoye_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT messages_litige_un_auteur_ck CHECK ((auteur_id IS NULL) <> (administrateur_id IS NULL))
);
COMMENT ON TABLE immoconnect.messages_litige IS 'Échanges entre le locataire, le propriétaire et l’Administrateur pendant un litige.';
COMMENT ON COLUMN immoconnect.messages_litige.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.messages_litige.litige_id IS 'Litige (Clé étrangère vers litiges)';
COMMENT ON COLUMN immoconnect.messages_litige.auteur_id IS 'Auteur s’il s’agit d’un propriétaire ou d’un locataire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.messages_litige.administrateur_id IS 'Auteur s’il s’agit de l’Administrateur (Clé étrangère vers administrateurs)';
COMMENT ON COLUMN immoconnect.messages_litige.contenu IS 'Texte';
COMMENT ON COLUMN immoconnect.messages_litige.envoye_le IS 'Envoi (Par défaut : maintenant)';

CREATE TABLE immoconnect.demandes_service_client (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero VARCHAR(12) NOT NULL UNIQUE
        CONSTRAINT demandes_service_cli_numero_ck CHECK (numero ~ '^SC-[0-9]{4,}$'),
    utilisateur_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    sujet VARCHAR(120) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE'
        CONSTRAINT demandes_service_cli_statut_ck CHECK (statut IN ('EN_ATTENTE', 'EN_COURS', 'CLOSE')),
    creee_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    close_le TIMESTAMPTZ
);
COMMENT ON TABLE immoconnect.demandes_service_client IS 'Demandes envoyées au service client IMMOConnect.';
COMMENT ON COLUMN immoconnect.demandes_service_client.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.demandes_service_client.numero IS 'Numéro (Unique ; forme SC-0153)';
COMMENT ON COLUMN immoconnect.demandes_service_client.utilisateur_id IS 'Demandeur (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.demandes_service_client.sujet IS 'Sujet';
COMMENT ON COLUMN immoconnect.demandes_service_client.statut IS 'Statut (Valeurs : EN_ATTENTE, EN_COURS, CLOSE ; par défaut EN_ATTENTE)';
COMMENT ON COLUMN immoconnect.demandes_service_client.creee_le IS 'Création (Par défaut : maintenant)';
COMMENT ON COLUMN immoconnect.demandes_service_client.close_le IS 'Clôture';

CREATE TABLE immoconnect.messages_service_client (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    demande_id BIGINT NOT NULL REFERENCES immoconnect.demandes_service_client (id),
    auteur_id BIGINT REFERENCES immoconnect.utilisateurs (id),
    administrateur_id BIGINT REFERENCES administration.administrateurs (id),
    contenu TEXT NOT NULL,
    envoye_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT messages_sc_un_auteur_ck CHECK ((auteur_id IS NULL) <> (administrateur_id IS NULL))
);
COMMENT ON TABLE immoconnect.messages_service_client IS 'Messages d’une demande au service client.';
COMMENT ON COLUMN immoconnect.messages_service_client.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.messages_service_client.demande_id IS 'Demande (Clé étrangère vers demandes_service_client)';
COMMENT ON COLUMN immoconnect.messages_service_client.auteur_id IS 'Auteur s’il s’agit de l’utilisateur (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.messages_service_client.administrateur_id IS 'Auteur s’il s’agit de l’Administrateur (Clé étrangère vers administrateurs)';
COMMENT ON COLUMN immoconnect.messages_service_client.contenu IS 'Texte';
COMMENT ON COLUMN immoconnect.messages_service_client.envoye_le IS 'Envoi (Par défaut : maintenant)';

CREATE TABLE immoconnect.plans_abonnement (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(40) NOT NULL UNIQUE,
    biens_max SMALLINT
        CONSTRAINT plans_abonnement_biens_max_ck CHECK (biens_max > 0),
    prix_mensuel_fcfa NUMERIC(12,0) NOT NULL
        CONSTRAINT plans_abonnement_prix_mensuel_fcfa_ck CHECK (prix_mensuel_fcfa >= 0),
    duree_mois SMALLINT NOT NULL DEFAULT 1
        CONSTRAINT plans_abonnement_duree_mois_ck CHECK (duree_mois > 0),
    actif BOOLEAN NOT NULL DEFAULT true
);
COMMENT ON TABLE immoconnect.plans_abonnement IS 'Formules proposées aux propriétaires. Remplie à la création de la base avec les plans de départ.';
COMMENT ON COLUMN immoconnect.plans_abonnement.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.plans_abonnement.nom IS 'Gratuit, Standard, Pro (Unique)';
COMMENT ON COLUMN immoconnect.plans_abonnement.biens_max IS 'Nombre de biens autorisés (Vide = illimité)';
COMMENT ON COLUMN immoconnect.plans_abonnement.prix_mensuel_fcfa IS 'Prix par mois (Supérieur ou égal à 0)';
COMMENT ON COLUMN immoconnect.plans_abonnement.duree_mois IS 'Durée d’une période (Par défaut : 1)';
COMMENT ON COLUMN immoconnect.plans_abonnement.actif IS 'Plan proposé (Par défaut : vrai)';

CREATE TABLE immoconnect.abonnements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    proprietaire_id BIGINT NOT NULL REFERENCES immoconnect.utilisateurs (id),
    plan_id BIGINT NOT NULL REFERENCES immoconnect.plans_abonnement (id),
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF'
        CONSTRAINT abonnements_statut_ck CHECK (statut IN ('ESSAI', 'ACTIF', 'EXPIRE', 'SUSPENDU')),
    debut DATE NOT NULL,
    fin DATE,
    reference_paiement VARCHAR(20),
    cree_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT abonnements_dates_ck CHECK (fin IS NULL OR fin >= debut)
);
COMMENT ON TABLE immoconnect.abonnements IS 'Abonnement de chaque propriétaire (paiement simulé).';
COMMENT ON COLUMN immoconnect.abonnements.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN immoconnect.abonnements.proprietaire_id IS 'Propriétaire (Clé étrangère vers utilisateurs)';
COMMENT ON COLUMN immoconnect.abonnements.plan_id IS 'Plan choisi (Clé étrangère vers plans_abonnement)';
COMMENT ON COLUMN immoconnect.abonnements.statut IS 'Statut (Valeurs : ESSAI, ACTIF, EXPIRE, SUSPENDU ; par défaut ACTIF)';
COMMENT ON COLUMN immoconnect.abonnements.debut IS 'Début';
COMMENT ON COLUMN immoconnect.abonnements.fin IS 'Fin (Vide pour le plan gratuit)';
COMMENT ON COLUMN immoconnect.abonnements.reference_paiement IS 'Référence du paiement simulé';
COMMENT ON COLUMN immoconnect.abonnements.cree_le IS 'Date (Par défaut : maintenant)';

CREATE TABLE administration.journal_administration (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_heure TIMESTAMPTZ NOT NULL DEFAULT now(),
    administrateur_id BIGINT REFERENCES administration.administrateurs (id),
    action VARCHAR(50) NOT NULL,
    objet_type VARCHAR(30),
    objet_id BIGINT,
    detail VARCHAR(255)
);
COMMENT ON TABLE administration.journal_administration IS 'Trace de toutes les actions de l’équipe d’administration (connexions, décisions, consultations de conversations). On ne fait qu’ajouter des lignes : jamais de modification ni de suppression.';
COMMENT ON COLUMN administration.journal_administration.id IS 'Identifiant (Clé primaire, numérotée automatiquement)';
COMMENT ON COLUMN administration.journal_administration.date_heure IS 'Moment de l’action (Par défaut : maintenant)';
COMMENT ON COLUMN administration.journal_administration.administrateur_id IS 'Auteur (vide pour une connexion échouée avec un numéro inconnu) (Clé étrangère vers administrateurs)';
COMMENT ON COLUMN administration.journal_administration.action IS 'Action faite (Ex. CONNEXION, PIECE_VALIDEE, COMPTE_SUSPENDU, ADMINISTRATEUR_CREE)';
COMMENT ON COLUMN administration.journal_administration.objet_type IS 'Type d’objet concerné';
COMMENT ON COLUMN administration.journal_administration.objet_id IS 'Identifiant de l’objet';
COMMENT ON COLUMN administration.journal_administration.detail IS 'Détail court (Jamais de mot de passe ni de contenu de message)';

CREATE INDEX codes_otp_utilisateur_id_idx ON immoconnect.codes_otp (utilisateur_id);
CREATE INDEX notifications_utilisateur_id_idx ON immoconnect.notifications (utilisateur_id);
CREATE INDEX journal_activite_utilisateur_id_idx ON immoconnect.journal_activite (utilisateur_id);
CREATE INDEX biens_proprietaire_id_idx ON immoconnect.biens (proprietaire_id);
CREATE INDEX administrateurs_cree_par_idx ON administration.administrateurs (cree_par);
CREATE INDEX pieces_administratives_utilisateur_id_idx ON immoconnect.pieces_administratives (utilisateur_id);
CREATE INDEX pieces_administratives_bien_id_idx ON immoconnect.pieces_administratives (bien_id);
CREATE INDEX pieces_administratives_verifiee_par_idx ON immoconnect.pieces_administratives (verifiee_par);
CREATE INDEX photos_bien_id_idx ON immoconnect.photos (bien_id);
CREATE INDEX photos_logement_id_idx ON immoconnect.photos (logement_id);
CREATE INDEX codes_invitation_logement_id_idx ON immoconnect.codes_invitation (logement_id);
CREATE INDEX codes_invitation_cree_par_idx ON immoconnect.codes_invitation (cree_par);
CREATE INDEX codes_invitation_utilise_par_idx ON immoconnect.codes_invitation (utilise_par);
CREATE INDEX contrats_logement_id_idx ON immoconnect.contrats (logement_id);
CREATE INDEX contrats_locataire_id_idx ON immoconnect.contrats (locataire_id);
CREATE INDEX contrats_code_invitation_id_idx ON immoconnect.contrats (code_invitation_id);
CREATE INDEX paiements_contrat_id_idx ON immoconnect.paiements (contrat_id);
CREATE INDEX paiements_echeance_id_idx ON immoconnect.paiements (echeance_id);
CREATE INDEX conversations_proprietaire_id_idx ON immoconnect.conversations (proprietaire_id);
CREATE INDEX conversations_locataire_id_idx ON immoconnect.conversations (locataire_id);
CREATE INDEX messages_conversation_id_idx ON immoconnect.messages (conversation_id);
CREATE INDEX messages_expediteur_id_idx ON immoconnect.messages (expediteur_id);
CREATE INDEX reclamations_logement_id_idx ON immoconnect.reclamations (logement_id);
CREATE INDEX reclamations_auteur_id_idx ON immoconnect.reclamations (auteur_id);
CREATE INDEX litiges_logement_id_idx ON immoconnect.litiges (logement_id);
CREATE INDEX litiges_ouvert_par_idx ON immoconnect.litiges (ouvert_par);
CREATE INDEX messages_litige_litige_id_idx ON immoconnect.messages_litige (litige_id);
CREATE INDEX messages_litige_auteur_id_idx ON immoconnect.messages_litige (auteur_id);
CREATE INDEX messages_litige_administrateur_id_idx ON immoconnect.messages_litige (administrateur_id);
CREATE INDEX demandes_service_client_utilisateur_id_idx ON immoconnect.demandes_service_client (utilisateur_id);
CREATE INDEX messages_service_client_demande_id_idx ON immoconnect.messages_service_client (demande_id);
CREATE INDEX messages_service_client_auteur_id_idx ON immoconnect.messages_service_client (auteur_id);
CREATE INDEX messages_service_client_administrateur_id_idx ON immoconnect.messages_service_client (administrateur_id);
CREATE INDEX abonnements_proprietaire_id_idx ON immoconnect.abonnements (proprietaire_id);
CREATE INDEX abonnements_plan_id_idx ON immoconnect.abonnements (plan_id);
CREATE INDEX journal_administration_administrateur_id_idx ON administration.journal_administration (administrateur_id);
CREATE UNIQUE INDEX contrats_un_seul_accepte_ux ON contrats (logement_id) WHERE statut = 'ACCEPTE';
CREATE UNIQUE INDEX paiements_un_seul_valide_ux ON paiements (echeance_id) WHERE statut = 'VALIDE';
CREATE UNIQUE INDEX comptes_reception_un_actif_ux ON comptes_reception (proprietaire_id) WHERE actif;
CREATE UNIQUE INDEX utilisateurs_email_ux ON utilisateurs (lower(email)) WHERE email IS NOT NULL;
CREATE INDEX echeances_statut_idx ON echeances (statut, date_limite);
CREATE INDEX notifications_non_lues_idx ON notifications (utilisateur_id) WHERE NOT lue;
CREATE INDEX journal_date_idx ON journal_activite (date_heure DESC);
CREATE INDEX journal_action_idx ON journal_activite (action);
CREATE INDEX journal_admin_date_idx ON administration.journal_administration (date_heure DESC);

CREATE FUNCTION journal_interdire_modification() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Le journal d''activité ne peut être ni modifié ni supprimé.'
        USING ERRCODE = 'insufficient_privilege';
END $$;
CREATE TRIGGER journal_lecture_seule BEFORE UPDATE OR DELETE ON journal_activite
    FOR EACH ROW EXECUTE FUNCTION journal_interdire_modification();
CREATE TRIGGER journal_pas_de_vidage BEFORE TRUNCATE ON journal_activite
    FOR EACH STATEMENT EXECUTE FUNCTION journal_interdire_modification();

CREATE TRIGGER journal_admin_lecture_seule BEFORE UPDATE OR DELETE ON administration.journal_administration
    FOR EACH ROW EXECUTE FUNCTION journal_interdire_modification();
CREATE TRIGGER journal_admin_pas_de_vidage BEFORE TRUNCATE ON administration.journal_administration
    FOR EACH STATEMENT EXECUTE FUNCTION journal_interdire_modification();

CREATE FUNCTION reclamations_date_maj() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN NEW.mise_a_jour_le := now(); RETURN NEW; END $$;
CREATE TRIGGER reclamations_maj BEFORE UPDATE ON reclamations
    FOR EACH ROW EXECUTE FUNCTION reclamations_date_maj();
CREATE FUNCTION parametres_date_maj() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN NEW.modifie_le := now(); RETURN NEW; END $$;
CREATE TRIGGER parametres_maj BEFORE UPDATE ON parametres_plateforme
    FOR EACH ROW EXECUTE FUNCTION parametres_date_maj();

COMMIT;
