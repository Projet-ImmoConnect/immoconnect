# Base de données IMMOConnect : scripts d'installation

PostgreSQL 18 recommandé (fonctionne aussi à partir de la version 16), pgAdmin 4 version 9.20.
Ces scripts sont générés à partir du dictionnaire des données : 28 tables en deux compartiments étanches.
- `immoconnect` (26 tables) : propriétaires, locataires, biens, contrats, loyers, échanges, abonnements, réglages.
- `administration` (2 tables) : les administrateurs et leur journal. Le back-end des propriétaires et des locataires n'y a aucun accès.

## Les fichiers, dans l'ordre

| Fichier | Rôle | Base où le lancer |
|---|---|---|
| `00_role_et_base.sql` | Crée les deux comptes de connexion (`immoconnect_app` pour le back-end des propriétaires et des locataires, `immoconnect_admin` pour le back-end Administrateur) et la base `immoconnect` | postgres |
| `01_tables.sql` | Crée les deux compartiments, les 28 tables, les contrôles, les index et les déclencheurs | immoconnect |
| `02_droits.sql` | Donne à chaque compte seulement les droits dont il a besoin ; jamais de suppression des données importantes | immoconnect |
| `03_donnees_initiales.sql` | Ajoute les réglages, les 3 plans d'abonnement et le premier administrateur | immoconnect |
| `04_verifier_installation.sql` | Affiche un bilan (nombre de tables, comptes, réglages) ; peut être relancé quand on veut | immoconnect |
| `05_tests_contraintes.sql` | Vérifie 45 règles, dont l'étanchéité des deux compartiments ; tout est annulé à la fin, la base reste intacte | immoconnect |
| `installer_base.sql` | Lance 00 à 04 d'un seul coup | postgres |

## Installer en une fois avec pgAdmin

1. Ouvrir pgAdmin, se connecter à PostgreSQL avec le compte `postgres`.
2. Clic droit sur le serveur PostgreSQL (rubrique Servers de pgAdmin), puis **PSQL Tool**.
3. Taper (avec le vrai chemin du dossier, barres obliques `/` même sous Windows) :
   `\i 'C:/IMMOConnect/immoconnect/base/sql/installer_base.sql'`
4. Répondre aux questions : mot de passe du compte `immoconnect_app`, puis celui du compte `immoconnect_admin` (différent, invisibles tous les deux), puis téléphone, prénom, nom et mot de passe du premier administrateur.
5. Lire le bilan affiché : 26 tables dans immoconnect, 2 dans administration, 1 administrateur, 0 propriétaire et locataire.
6. Pour vérifier les règles : clic droit sur la base `immoconnect`, **PSQL Tool**, puis `\i 'C:/IMMOConnect/immoconnect/base/sql/05_tests_contraintes.sql'`.

## Créer la base de l'équipe, en ligne (une seule fois, par un seul membre)

La base de l'équipe est une base PostgreSQL 18 ordinaire, placée en ligne chez Neon (offre gratuite) pour que chacun s'y connecte avec sa propre connexion Internet. Ce sont les mêmes scripts.

1. Créer un compte gratuit sur neon.com avec l'adresse e-mail de l'équipe, puis un projet « immoconnect » (PostgreSQL 18, région Europe). Neon donne une adresse (du type `ep-xxxx.eu-central-1.aws.neon.tech`), un utilisateur propriétaire et son mot de passe.
2. Dans pgAdmin : **Register > Server**. Onglet Connection : Host = l'adresse donnée par Neon, Port 5432, Maintenance database `neondb`, Username et Password = ceux donnés par Neon. Onglet Parameters : **SSL mode = require**.
3. Clic droit sur ce serveur > **PSQL Tool**, puis `\i 'C:/IMMOConnect/immoconnect/base/sql/installer_base.sql'`. Les questions sont les mêmes ; choisir des mots de passe longs (16 caractères au moins, lettres et chiffres) et l'identifiant administrateur de l'équipe.
4. Chaque membre peut ensuite ajouter ce serveur dans son pgAdmin (même méthode) pour voir toutes les données de l'équipe.

Dans cette base, le compte propriétaire de Neon remplace le compte `postgres` : c'est lui qui crée les comptes, la base, les tables et les droits.

## En ligne de commande

    psql -U postgres -d postgres -f installer_base.sql
    psql -U postgres -d immoconnect -f 05_tests_contraintes.sql

## Règles de sécurité

- Aucun mot de passe n'est écrit dans ces fichiers ni dans Git : ils sont demandés à l'écran.
- Les mots de passe des comptes `immoconnect_app` et `immoconnect_admin` sont rangés dans le coffre-fort chiffré de WildFly par le script d'installation du serveur, jamais dans Git.
- Le premier administrateur est le seul compte créé par script. Les suivants sont créés par un administrateur dans l'application Administrateur. Le back-end des propriétaires et des locataires ne peut ni voir ni créer un administrateur : la base le refuse.
- Le journal d'activité et le journal d'administration ne peuvent être ni modifiés ni supprimés, même par le compte `postgres`.
- Le script 03 ne s'exécute qu'une fois : sur une base déjà initialisée, il s'arrête sans rien changer.
- Au départ, la base ne contient aucune donnée d'exemple. Les données viennent ensuite des inscriptions et des actions réelles, et elles restent enregistrées.
