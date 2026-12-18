# IMMOConnect

**Application de gestion locative pour la Côte d'Ivoire.**

IMMOConnect met en relation les propriétaires et leurs locataires dans un seul outil. Le propriétaire publie ses biens, invite ses locataires, établit les contrats et suit ses loyers. Le locataire rejoint son logement, accepte son contrat, paie son loyer par Mobile Money et garde ses reçus en PDF. Une équipe d'administration surveille la plateforme depuis une application séparée.

Projet du **Groupe 7, Institut Ivoirien de Technologie**.

| Élément | Choix |
|---|---|
| Langage | Java 25 |
| Applications de bureau | JavaFX 25 |
| Serveur | Jakarta EE 11 (REST, CDI, JPA, JSON-B) sur WildFly 42 |
| Base de données | PostgreSQL 18, gérée avec pgAdmin |
| Construction | Maven 3.9, projet en cinq modules |
| Sécurité | Jetons JWT (bibliothèque JJWT), mots de passe hachés avec BCrypt |
| Tests des échanges | Collection Bruno, scripts de contrôle SQL |

## Sommaire

1. [Présentation](#1-présentation)
2. [Les applications et leurs écrans](#2-les-applications-et-leurs-écrans)
3. [Les parcours, étape par étape](#3-les-parcours-étape-par-étape)
4. [Les règles de gestion](#4-les-règles-de-gestion)
5. [Architecture technique](#5-architecture-technique)
6. [La base de données](#6-la-base-de-données)
7. [Les échanges avec le serveur](#7-les-échanges-avec-le-serveur)
8. [Sécurité](#8-sécurité)
9. [Organisation du code](#9-organisation-du-code)
10. [Prérequis](#10-prérequis)
11. [Installation](#11-installation)
12. [Utilisation au quotidien](#12-utilisation-au-quotidien)
13. [Développement](#13-développement)
14. [Dépannage](#14-dépannage)

---

## 1. Présentation

### Le besoin

En Côte d'Ivoire, la location se gère souvent sans outil : les loyers se paient de la main à la main ou par Mobile Money sans trace claire, les reçus se perdent, les contrats sont rédigés à la main et les problèmes du logement se règlent par téléphone. Quand un désaccord survient, il n'existe aucun historique fiable.

### La solution

IMMOConnect rassemble tout le cycle de la location au même endroit :

- le bien et ses logements, avec photos ;
- le rattachement du locataire par un code d'invitation ;
- le contrat de bail, accepté par les deux parties, en PDF ;
- les échéances mensuelles, le paiement Mobile Money et les reçus en PDF ;
- les réclamations, la messagerie et la médiation en cas de litige ;
- un journal qui garde la trace de chaque action importante.

### Les utilisateurs

| Utilisateur | Application | Ce qu'il fait |
|---|---|---|
| **Visiteur** | IMMOConnect | Découvre l'application sans compte (« Mode découverte ») : les espaces sont vides et chaque action propose de créer un compte. |
| **Propriétaire** | IMMOConnect | Publie ses biens, invite et confirme ses locataires, établit les contrats, suit les loyers, répond aux réclamations, choisit un abonnement. |
| **Locataire** | IMMOConnect | Rejoint son logement avec un code, accepte son contrat, paie son loyer et sa caution, garde ses reçus, signale les problèmes. |
| **Administrateur** | IMMOConnect Admin | Surveille la plateforme : comptes, pièces, biens, contrats, paiements, abonnements, litiges, service client, sécurité, paramètres. |

Un compte est soit propriétaire, soit locataire. Les administrateurs ont des comptes à part, dans un compartiment séparé de la base.

### Ce qui est simulé

Trois services extérieurs sont **simulés**. Ils se comportent comme les vrais, mais rien ne sort de l'application :

| Service | Fonctionnement simulé |
|---|---|
| Paiement Mobile Money (Orange Money, MTN MoMo, Moov Money, Wave) | Le paiement est accepté après un court délai et reçoit une référence d'opérateur fictive. Aucun argent ne circule. |
| Code de vérification par SMS | Le code à 6 chiffres est affiché à l'écran au lieu d'être envoyé par SMS. |
| Paiement des abonnements | Passe par la même passerelle simulée que les loyers. |

La passerelle de paiement est une interface Java (`PasserelleDePaiement`) : un vrai agrégateur de paiement peut remplacer l'implémentation simulée sans changer le reste du code.

---

## 2. Les applications et leurs écrans

Les codes entre parenthèses (P01, L08, A12...) renvoient aux écrans des maquettes. Les fenêtres font 1280 × 720 pixels au minimum.

### IMMOConnect (propriétaires, locataires, visiteurs)

**Démarrage et accès**

| Écran | Rôle |
|---|---|
| C00 Démarrage | Vérifie que le serveur répond. Sinon, propose de réessayer ou de changer l'adresse du serveur. |
| E01 à E03 Présentation | Trois pages de présentation, montrées au premier lancement. |
| C01 Accueil | Créer un compte, se connecter ou visiter sans compte. |
| C02 Choix du profil | Propriétaire ou locataire. |
| C03 Inscription | Nom, prénom, téléphone, e-mail facultatif, mot de passe ; fenêtre de confirmation avant l'envoi. |
| C04 Vérification | Saisie du code à 6 chiffres. |
| C05 Connexion | Téléphone et mot de passe. |
| C06 Mot de passe oublié | Code de vérification puis nouveau mot de passe. |
| V02 à V05 Visite | Espaces vides, bandeau « Mode découverte », fenêtre « Créer un compte » à chaque action. |

**Barre de navigation du bas**

| Espace | Onglets |
|---|---|
| Propriétaire | Accueil · Mes biens · Loyers · Messages · Profil |
| Locataire | Accueil · Mes logements · Mes loyers · Messages · Profil |

La barre du haut porte la **cloche des notifications** et le bouton d'**aide** (service client).

**Espace Propriétaire**

| Écran | Rôle |
|---|---|
| P01 Accueil | Chiffres clés (biens publiés, logements occupés, loyers encaissés du mois, loyers en retard), actions à traiter, raccourcis. |
| P02 Mes biens | Liste des biens avec leur statut. |
| P03 à P09 Publier un bien | Assistant en 7 étapes (voir [3.2](#32-le-propriétaire-publie-un-bien)). |
| P23 Bien publié | Confirmation de la publication. |
| P10 Détail d'un bien | Photos, informations, logements ; ajouter ou modifier un logement, retirer ou remettre en ligne le bien. |
| P11 Inviter un locataire | Choix du logement libre et création d'un code. |
| P22 Codes d'invitation | Codes créés, utilisés, confirmés, expirés ou annulés. |
| P12 Confirmer un locataire | Accepter ou refuser la personne qui a saisi le code. |
| P13 Mes locataires | Locataires confirmés et leur logement. |
| P14 Établir un contrat | Date de début, durée, loyer, charges, caution, jour d'échéance, conditions. |
| P15 Contrats | Liste et détail des contrats, PDF, résiliation. |
| P16 Loyers | Échéances de tous les logements, encaissements, retards. |
| P17 Détail d'un paiement | Opérateur, référence, date, reçu. |
| P18 Reçus | Quittances de loyer et reçus de caution, en PDF. |
| P19 Réclamations reçues | Suivi et changement de statut. |
| P20 Litiges | Litiges en cours et terminés. |
| P21 Abonnement | Plan actuel et changement de plan. |
| P24 Compte de réception | Numéro Mobile Money qui reçoit les loyers. |

**Espace Locataire**

| Écran | Rôle |
|---|---|
| L01 Accueil | Logement, échéances, contrat à accepter, actions à faire. |
| L02, L03 Rejoindre un logement | Saisie du code, puis attente de la confirmation du propriétaire. |
| L04, L05 Mes logements | Logements rattachés et leur détail. |
| L06 Contrat | Lecture, acceptation ou refus, PDF. |
| L07 Mes loyers | Montant dû, échéances, historique des paiements. |
| L08, L09 Payer | Choix de l'opérateur, numéro, confirmation, résultat ; même parcours pour la caution. |
| L10 Mes reçus | Reçus en PDF. |
| L11, L12 Réclamations | Nouvelle réclamation avec photos, suivi. |
| L13 Litiges | Litiges ouverts et échanges avec le médiateur. |

**Écrans communs aux deux espaces**

| Écran | Rôle |
|---|---|
| C07 Profil | Informations du compte, modification, accès aux autres rubriques, déconnexion. |
| C08 Paramètres | Alertes et notifications, changement du mot de passe. |
| C09 Mes pièces | Dépôt de pièces justificatives (photo ou PDF) et leur statut de vérification. |
| C10 Notifications | Liste des notifications, marquées lues une par une ou toutes ensemble. |
| C11 Messagerie | Une conversation par logement entre le propriétaire et son locataire. |
| C12, C14 Aide et service client | Demandes au service client et leurs réponses. |
| C13 Supprimer mon compte | Avec le mot de passe, si aucun contrat n'est proposé ou en cours. |

### IMMOConnect Admin (administration)

| Écran | Rôle |
|---|---|
| A01 Connexion | Téléphone et mot de passe d'administrateur. |
| A01b Nouveau mot de passe | Obligatoire à la première connexion avec un mot de passe provisoire. |
| A02 Tableau de bord | Utilisateurs, pièces à vérifier, litiges ouverts, abonnements actifs, activité récente ; mis à jour toutes les 15 secondes. |
| A03, A04 Utilisateurs | Recherche par rôle, statut ou nom ; fiche complète ; suspendre, réactiver, déverrouiller. |
| A05, A06 Pièces | File d'attente des pièces, aperçu du fichier, vérifier ou refuser avec un motif. |
| A13 Journal | Toute l'activité de la plateforme, par page, avec filtre par action. |
| A16 Plus | Accès aux autres rubriques et au compte de l'administrateur. |
| A07 Biens et logements | Consultation de tous les biens publiés. |
| A08 Contrats et paiements | Consultation des contrats et des paiements, total encaissé. |
| A09 Abonnements | Suspendre ou rétablir un abonnement. |
| A10 Plans | Créer ou modifier les plans d'abonnement. |
| A11, A12 Litiges | Médiation : messages aux deux parties et décision. |
| A17 Service client | Répondre aux demandes et les clore. |
| A14 Sécurité | Comptes verrouillés, connexions échouées, actions des administrateurs. |
| A15 Paramètres | Réglages de la plateforme (voir [section 4](#4-les-règles-de-gestion)). |
| A18 Équipe d'administration | Ajouter un administrateur, le suspendre, lui donner un mot de passe provisoire. |

---

## 3. Les parcours, étape par étape

### 3.1 Créer un compte

1. Sur l'écran d'accueil, choisir **Créer un compte**, puis **Propriétaire** ou **Locataire**.
2. Saisir le nom, le prénom, le téléphone (10 chiffres), l'e-mail (facultatif) et un mot de passe (8 caractères au moins, avec au moins une lettre et un chiffre).
3. Vérifier ses informations dans la fenêtre de confirmation.
4. Saisir le code de vérification à 6 chiffres (affiché à l'écran, car l'envoi du SMS est simulé). Le code est valable 5 minutes et autorise 3 essais. Un nouveau code peut être demandé au bout d'une minute.
5. Le compte est actif et l'espace s'ouvre directement.

Le mot de passe oublié suit le même principe : code de vérification, puis nouveau mot de passe.

### 3.2 Le propriétaire publie un bien

L'assistant de publication compte **7 étapes** :

| Étape | Contenu |
|---|---|
| 1. Type | Immeuble, cité, villa ou maison, appartement, studio, chambre, boutique ou bureau, magasin ou entrepôt. |
| 2. Description | Nom du bien, description facultative, nombre de niveaux pour un immeuble. |
| 3. Logements | Pour un immeuble ou une cité : la liste des logements (nom, étage ou lot, pièces, meublé ou non, loyer, charges). Pour les autres types, le bien forme un seul logement. |
| 4. Adresse | Commune, quartier, précisions. |
| 5. Photos | Jusqu'à 6 photos (JPG ou PNG, 2 Mo au plus chacune), réduites automatiquement. |
| 6. Conditions | Loyer et charges (bien à un seul logement) et caution demandée : sans caution, 1 mois ou 2 mois de loyer. |
| 7. Publier | Récapitulatif et publication. |

Le nombre de biens publiés est limité par le **plan d'abonnement** du propriétaire (voir [3.12](#312-les-abonnements)). Un bien peut ensuite être retiré puis remis en ligne, et ses logements peuvent être ajoutés ou modifiés.

### 3.3 Le propriétaire invite un locataire

1. Depuis un bien, choisir un **logement libre** et créer un code d'invitation.
2. Le code a la forme `ABC-DEF-GHJ` (lettres et chiffres faciles à lire, sans 0, O, 1 ni I). Il est valable **7 jours**.
3. Un seul code est valable à la fois pour un logement : en créer un nouveau annule les anciens codes non utilisés.
4. Le propriétaire transmet le code au futur locataire (de vive voix, par SMS, par WhatsApp...).

### 3.4 Le locataire rejoint son logement

1. Dans l'onglet **Mes logements**, choisir **Rejoindre un logement** et saisir le code.
2. Le code passe au statut « utilisé » et le propriétaire reçoit une notification.
3. Le locataire attend la confirmation.

### 3.5 Le propriétaire confirme le locataire

- **Confirmer** : le logement devient **occupé** et une **conversation** s'ouvre entre le propriétaire et le locataire.
- **Refuser** : le code est refusé et le logement reste libre.

### 3.6 Le contrat de bail

1. Le propriétaire établit le contrat pour un locataire confirmé : date de début, durée (1 à 120 mois), loyer, charges, caution, jour d'échéance (du 1er au 28 du mois), conditions.
2. La **caution ne peut pas dépasser 2 mois de loyer**.
3. Le contrat reçoit un numéro (`CT-0001`, `CT-0002`...) et passe au statut **proposé**. Le locataire est notifié.
4. Le locataire lit le contrat (et peut le télécharger en PDF), puis **l'accepte** ou **le refuse**.
5. À l'acceptation, IMMOConnect crée automatiquement **une échéance par mois** pour toute la durée du contrat (loyer + charges).
6. Le propriétaire peut **résilier** un contrat en cours : le logement redevient libre.

Un logement ne peut avoir qu'un seul contrat proposé ou accepté à la fois.

### 3.7 Les loyers, les paiements et les reçus

**Statut d'une échéance**

| Statut | Signification |
|---|---|
| À venir | La date limite est dans plus de 10 jours. |
| À payer | La date limite est dans 10 jours ou moins. |
| En retard | La date limite est passée. |
| Payé | Le paiement a été validé. |

**Payer un loyer**

1. Le locataire choisit l'échéance, puis l'opérateur (Orange Money, MTN MoMo, Moov Money ou Wave) et le numéro qui paie.
2. Une fenêtre de confirmation récapitule le montant et le numéro.
3. Le paiement passe par la passerelle simulée. Il reçoit une référence (`PAY-000001`...) et la référence de l'opérateur.
4. L'échéance passe à **Payé** et un **reçu** est créé : quittance de loyer (`QT-000001`) ou reçu de caution (`RC-000001`), téléchargeable en PDF.
5. Le propriétaire est notifié et voit l'encaissement dans **Loyers**.

Une échéance déjà payée ne peut pas être payée une seconde fois, et la caution ne se paie qu'une fois par contrat. Le propriétaire indique dans **Compte de réception** le numéro Mobile Money qui reçoit ses loyers.

### 3.8 Les réclamations

1. Le locataire signale un problème : catégorie (panne ou réparation, eau ou électricité, sécurité, voisinage, autre), description et jusqu'à 3 photos.
2. Le propriétaire fait avancer la réclamation : **vue**, **en cours**, **résolue**.
3. Le locataire peut la **clôturer** ou la **rouvrir**.
4. Si le problème persiste, un **litige** peut être ouvert depuis la réclamation, qui passe alors « en litige ».

### 3.9 Les litiges et la médiation

1. Un litige est ouvert depuis une réclamation, ou directement pour un logement, avec un motif. Il reçoit une référence (`LIT-0001`...).
2. Le propriétaire, le locataire et l'administrateur échangent des messages dans le litige.
3. L'administrateur prend une décision : **en médiation**, **résolu à l'amiable**, **clos** ou **clos sans accord**.
4. Un litige terminé ne reçoit plus de messages.

### 3.10 La messagerie et les notifications

- Chaque logement occupé a **une conversation** entre le propriétaire et le locataire. Les messages font 1 000 caractères au plus et ne sont jamais modifiés ni supprimés.
- Les **notifications** signalent les événements importants : code utilisé, locataire confirmé ou refusé, contrat proposé, accepté, refusé ou résilié, paiement validé ou reçu, réclamation, litige, message, pièce vérifiée, réponse du service client, abonnement. La cloche affiche un point rouge quand des notifications ne sont pas lues.

### 3.11 Les pièces justificatives

- Le propriétaire peut déposer : carte d'identité, passeport, ADU, ACD, titre foncier, justificatif de domicile, bulletin de salaire.
- Le locataire peut déposer : carte d'identité, passeport, justificatif de domicile, bulletin de salaire.
- Chaque pièce (photo ou PDF) suit les statuts **déposée**, **en vérification**, **vérifiée** ou **refusée** (avec un motif). L'administrateur la vérifie depuis son application.

### 3.12 Les abonnements

| Plan | Biens publiés | Prix par mois |
|---|---|---|
| Gratuit | 1 | 0 FCFA |
| Standard | 5 | 5 000 FCFA |
| Pro | illimité | 15 000 FCFA |

Sans abonnement actif, le propriétaire est sur le plan Gratuit. La souscription se paie par la passerelle simulée et dure un mois. L'administrateur peut suspendre un abonnement : le propriétaire repasse alors sur le plan Gratuit. Les plans se créent et se modifient depuis l'application d'administration.

### 3.13 Le service client

1. Depuis **Aide**, l'utilisateur envoie une demande. Elle reçoit une référence (`SC-0001`...).
2. L'administrateur répond : la demande passe **en cours**.
3. L'administrateur la **clôt** une fois réglée.

### 3.14 Le profil et la suppression du compte

- Le profil permet de modifier ses informations, ses préférences et son mot de passe.
- La suppression du compte demande le mot de passe et n'est possible que si **aucun contrat n'est proposé ou en cours**. Le compte passe au statut « supprimé » ; l'historique (paiements, journal) est conservé.

### 3.15 L'administration

- Le **premier administrateur** est créé à l'installation de la base. Les suivants sont créés depuis **Plus > Équipe d'administration**, avec un **mot de passe provisoire** montré une seule fois et à changer à la première connexion.
- Il reste toujours au moins un administrateur actif.
- Chaque action d'un administrateur est inscrite dans le **journal d'administration**.

---

## 4. Les règles de gestion

### Réglages de la plateforme

Ces valeurs sont rangées dans la table `parametres_plateforme` et se modifient depuis l'écran **Paramètres** de l'administration.

| Réglage | Valeur de départ | Effet |
|---|---|---|
| `code_invitation_validite_jours` | 7 | Durée de validité d'un code d'invitation |
| `caution_mois_max` | 2 | Caution maximale d'un logement, en mois de loyer |
| `code_otp_validite_minutes` | 5 | Durée de validité d'un code de vérification |
| `code_otp_essais_max` | 3 | Essais autorisés pour un code de vérification |
| `connexion_tentatives_max` | 5 | Connexions échouées avant verrouillage du compte |
| `connexion_verrouillage_minutes` | 15 | Durée du verrouillage |
| `photos_max_par_bien` | 6 | Photos par bien |
| `photo_taille_max_mo` | 2 | Taille maximale d'une photo, en Mo |
| `reclamation_images_max` | 3 | Photos par réclamation |
| `message_longueur_max` | 1000 | Longueur maximale d'un message |
| `tableau_bord_actualisation_s` | 15 | Actualisation du tableau de bord, en secondes |
| `rappel_echeance_jours_avant` | 3 | Délai de rappel avant une échéance |
| `paiement_mode` | SIMULE | Mode de la passerelle de paiement |
| `devise` | XOF | Franc CFA (BCEAO) |
| `fuseau_horaire` | Africa/Abidjan | Heure affichée dans l'application |

### Autres règles

| Règle | Détail |
|---|---|
| Téléphone | 10 chiffres, un seul compte par numéro. |
| Mot de passe des utilisateurs | 8 caractères au moins, avec au moins une lettre et un chiffre. |
| Mot de passe des administrateurs | 10 caractères au moins, avec au moins une lettre et un chiffre. |
| Rôles à l'inscription | Seulement propriétaire ou locataire : aucune inscription ne crée un administrateur. |
| Durée d'un contrat | De 1 à 120 mois. |
| Jour d'échéance | Du 1er au 28 du mois. |
| Contrat par logement | Un seul contrat proposé ou accepté à la fois. |
| Code d'invitation | Un seul code valable par logement ; le logement doit être libre. |
| Fichiers acceptés | JPG, PNG et PDF, contrôlés sur leur contenu réel et pas seulement sur leur nom. |
| Paiement | Une échéance payée ne peut pas être payée deux fois ; un paiement n'est jamais supprimé. |
| Reçus | Créés automatiquement après chaque paiement validé, jamais modifiés. |
| Journaux | On ne fait qu'y ajouter des lignes : ni modification ni suppression, même par le compte `postgres`. |
| Données de départ | Aucune donnée d'exemple : un compte neuf voit des écrans vides. |

### Messages d'erreur

Toutes les erreurs viennent d'un **catalogue unique de 32 codes** (`commun/.../erreurs/CodeErreur.java`). Chaque code a un statut HTTP et un message en français, affiché tel quel. Quand l'erreur concerne une saisie, le champ est entouré en rouge.

| Code | Statut | Message affiché |
|---|---|---|
| CHAMP_INVALIDE | 400 | Vérifiez le champ indiqué en rouge. |
| ROLE_INTERDIT | 400 | Ce type de compte ne peut pas être créé. |
| CODE_INCORRECT | 400 | Code incorrect. Il vous reste {n} essais. |
| CODE_EXPIRE | 400 | Ce code a expiré. Demandez un nouveau code. |
| CODE_INVALIDE | 400 | Ce code n'est plus valable. Demandez un nouveau code au propriétaire. |
| CAUTION_TROP_ELEVEE | 400 | La caution ne peut pas dépasser 2 mois de loyer. |
| BIEN_INCOMPLET | 400 | Complétez le bien avant de le publier : il manque {champ}. |
| MESSAGE_TROP_LONG | 400 | Le message ne peut pas dépasser 1 000 caractères. |
| FORMAT_FICHIER | 400 | Format non accepté. Choisissez un fichier PDF, JPG ou PNG. |
| NON_CONNECTE | 401 | Votre session a expiré. Reconnectez-vous. |
| IDENTIFIANTS_INCORRECTS | 401 | Téléphone ou mot de passe incorrect. |
| PAIEMENT_REFUSE | 402 | Paiement refusé par l'opérateur. Aucun montant n'a été débité. |
| ACCES_REFUSE | 403 | Vous n'avez pas accès à cet élément. |
| ESPACE_INTERDIT | 403 | Ce compte ne peut pas se connecter à cette application. |
| COMPTE_SUSPENDU | 403 | Ce compte est suspendu. Contactez le service client. |
| LIMITE_DU_PLAN | 403 | Votre plan permet {n} biens publiés. Passez à un plan supérieur. |
| MOT_DE_PASSE_PROVISOIRE | 403 | Choisissez d'abord votre nouveau mot de passe. |
| INTROUVABLE | 404 | Cet élément n'existe pas ou a été retiré. |
| TELEPHONE_DEJA_UTILISE | 409 | Ce numéro a déjà un compte. Connectez-vous. |
| NOM_DEJA_UTILISE | 409 | Ce nom est déjà utilisé. |
| LOGEMENT_OCCUPE | 409 | Ce logement a déjà un locataire. |
| DEJA_PAYE | 409 | Cette échéance est déjà payée. |
| CONTRAT_EN_COURS | 409 | Impossible : un contrat est en cours. |
| ACTION_IMPOSSIBLE | 409 | Cette action n'est plus possible dans l'état actuel. |
| PLAN_INDISPONIBLE | 409 | Ce plan n'est plus proposé. |
| TROP_DE_FICHIERS | 409 | Nombre maximal de photos atteint. |
| FICHIER_TROP_GROS | 413 | Fichier trop lourd : {max} Mo au plus. |
| COMPTE_VERROUILLE | 423 | Trop d'essais. Compte verrouillé jusqu'à {heure}. |
| TROP_D_ESSAIS | 429 | Trop d'essais. Demandez un nouveau code. |
| TROP_TOT | 429 | Patientez une minute avant de demander un nouveau code. |
| ERREUR_SERVEUR | 500 | Un problème est survenu. Réessayez dans un instant. |
| CONNEXION_IMPOSSIBLE | 503 | IMMOConnect n'arrive pas à se connecter. Vérifiez le réseau, puis réessayez. |

---

## 5. Architecture technique

### Vue d'ensemble

```
 Ordinateur de chaque membre
 ┌──────────────────────────────┐              ┌─────────────────────── WildFly 42 ───────────────────────┐
 │ IMMOConnect                  │  localhost   │ Back-end des propriétaires et des locataires             │
 │ (propriétaires, locataires)  │ ───────────► │ immoconnect.war  ·  compte immoconnect_app               │──┐
 └──────────────────────────────┘              │                                                          │  │
 ┌──────────────────────────────┐  localhost   │ Back-end Administrateur (séparé)                         │  │ connexion
 │ IMMOConnect Admin            │ ───────────► │ immoconnect-admin.war  ·  compte immoconnect_admin       │──┤ chiffrée
 │ (administration)             │   seulement  └──────────────────────────────────────────────────────────┘  │
 └──────────────────────────────┘                                                                             ▼
                 PostgreSQL 18 : une base « immoconnect », deux compartiments étanches
                 immoconnect (26 tables)  ·  administration (2 tables)
```

Le projet suit une architecture **client-serveur en trois niveaux** :

1. **Les applications de bureau (JavaFX)** affichent les écrans et envoient des requêtes au serveur. Elles ne contiennent aucun secret ; toutes les règles de gestion sont appliquées par le serveur.
2. **Les deux back-ends (Jakarta EE sur WildFly)** contrôlent chaque requête, appliquent les règles de gestion et parlent à la base.
3. **La base PostgreSQL** garde les données et fait elle-même respecter les règles essentielles (contraintes, droits, déclencheurs).

### Pourquoi deux back-ends ?

L'administration est **séparée** de l'application des utilisateurs, à tous les niveaux :

| | Back-end des propriétaires et des locataires | Back-end Administrateur |
|---|---|---|
| Fichier déployé | `immoconnect.war` (module `backend`) | `immoconnect-admin.war` (module `backend-admin`) |
| Adresse | `http://localhost:8080/immoconnect/api` | `http://localhost:8080/immoconnect-admin/api` |
| Qui peut l'appeler | Les applications IMMOConnect | Seulement l'ordinateur où il tourne ; tout relais est refusé |
| Compte de base de données | `immoconnect_app` : compartiment `immoconnect` seulement | `immoconnect_admin` : lit tout, ne modifie que ce qui relève de l'administration |
| Clé des jetons | `IMMOCONNECT_CLE_JETON` | `IMMOCONNECT_CLE_JETON_ADMIN` |
| Durée d'un jeton | 8 heures | 4 heures |

Un jeton de l'un n'est jamais accepté par l'autre. Même si l'application des utilisateurs était détournée, elle ne pourrait ni voir ni créer un administrateur.

### Les deux bases possibles

| | Base de l'équipe | Base de l'ordinateur |
|---|---|---|
| Où | En ligne, chez Neon (PostgreSQL 18) | PostgreSQL installé sur l'ordinateur |
| Internet | Nécessaire | Pas nécessaire |
| Données | Partagées par toute l'équipe | Propres à cet ordinateur |

Le script `serveur/changer_de_base.ps1` passe de l'une à l'autre.

### Le chemin d'une action : payer un loyer

1. **Écran L08** (`client/.../ecrans/espace/EcransLocataire.java`) : le locataire choisit l'opérateur et le numéro, puis confirme.
2. **Service de l'application** (`ServiceGestion.payer`) : la demande part en arrière-plan (`Taches`), pour que l'écran ne se fige pas.
3. **Échange HTTP** (`ApiClient`) : `POST /immoconnect/api/paiements` avec le jeton de la session dans l'en-tête `Authorization`.
4. **Filtre de sécurité** (`FiltreJeton`) : vérifie le jeton et le rôle `LOCATAIRE`.
5. **Ressource REST** (`PaiementRessource`) : reçoit la demande et appelle le service.
6. **Service** (`PaiementService.payer`, dans une transaction) : vérifie que l'échéance appartient au locataire et n'est pas déjà payée, appelle la passerelle de paiement, enregistre le paiement, passe l'échéance à « Payé », crée le reçu, notifie le propriétaire et écrit dans le journal.
7. **Base de données** : les entités JPA (`Paiement`, `Echeance`, `Recu`) sont enregistrées par Hibernate.
8. **Réponse** : le serveur renvoie le paiement en JSON ; l'écran L09 affiche « Paiement validé » et le bouton de téléchargement du reçu.

En cas d'erreur, le serveur renvoie `{"code", "message", "champ"}` et l'écran affiche le message sous le bouton.

### Les couches d'un back-end

| Paquet | Rôle |
|---|---|
| `api` | Ressources REST (JAX-RS) : une classe par adresse, sans règle de gestion. |
| `securite` | Filtre des jetons, annotations `@Public` et `@RolesRequis`, hachage BCrypt, création des jetons. |
| `service` | Règles de gestion, transactions (`@Transactional`), notifications, journal. |
| `entite` | Entités JPA, une par table. |
| `depot` | Requêtes réutilisées sur les comptes et les codes de vérification. |
| `paiement` | Passerelle de paiement et son implémentation simulée. |
| `pdf` | Générateur de PDF sans bibliothèque externe (contrats, quittances, reçus). |
| `fichiers` | Enregistrement et contrôle des fichiers déposés. |
| `erreurs` | Traduction des erreurs en réponses HTTP. |

### Les applications JavaFX

| Paquet | Rôle |
|---|---|
| `ui` | Kit graphique partagé par les deux applications : gabarits de fenêtre, composants (boutons, champs, cartes, badges, listes, onglets, assistant en étapes), icônes, fenêtres de confirmation, thème. |
| `services` | Échanges avec le serveur (`ApiClient`), session en mémoire (`Session`), tâches de fond (`Taches`), adresse du serveur (`Config`). |
| `ecrans/compte` | Démarrage, accueil, inscription, vérification, connexion, mot de passe oublié. |
| `ecrans/espace` | Espaces Propriétaire et Locataire, écrans communs, visite sans compte. |

Toutes les couleurs, tailles et polices viennent d'**une seule feuille de style** (`client/src/main/resources/css/immoconnect.css`). Chaque espace a sa couleur. Toute action qui engage l'utilisateur (payer, envoyer un contrat, créer un code...) passe par une **fenêtre de confirmation**.

---

## 6. La base de données

### Deux compartiments

La base `immoconnect` contient **28 tables** réparties en deux schémas :

- `immoconnect` (26 tables) : tout ce qui concerne les propriétaires et les locataires ;
- `administration` (2 tables) : les administrateurs et leur journal.

Le compte `immoconnect_app` n'a **aucun accès** au schéma `administration`. Les droits sont donnés **table par table et colonne par colonne** : chaque compte ne peut modifier que ce dont il a besoin.

### Les tables

| Table | Contenu |
|---|---|
| `utilisateurs` | Comptes des propriétaires et des locataires. |
| `preferences` | Réglages personnels de chaque utilisateur. |
| `codes_otp` | Codes de vérification (inscription, mot de passe oublié). |
| `notifications` | Centre de notifications de chaque utilisateur. |
| `journal_activite` | Trace de toutes les actions importantes, jamais modifiée ni supprimée. |
| `pieces_administratives` | Pièces déposées par les utilisateurs et vérifiées par l'administration. |
| `parametres_plateforme` | Réglages généraux de la plateforme. |
| `biens` | Propriétés publiées par les propriétaires. |
| `logements` | Unités louables : appartement d'un immeuble, villa d'une cité, ou le bien entier. |
| `photos` | Photos d'un bien ou d'un logement. |
| `codes_invitation` | Codes qui rattachent un locataire à un logement. |
| `contrats` | Contrats de bail. |
| `echeances` | Loyers mensuels créés à partir du contrat. |
| `paiements` | Paiements des loyers et des cautions, jamais supprimés. |
| `recus` | Quittances et reçus de caution, jamais modifiés. |
| `comptes_reception` | Numéro Mobile Money où le propriétaire reçoit ses loyers. |
| `conversations` | Une conversation par logement entre le propriétaire et son locataire. |
| `messages` | Messages des conversations, ni modifiés ni supprimés. |
| `reclamations` | Problèmes signalés par les locataires. |
| `reclamation_images` | Photos jointes aux réclamations. |
| `litiges` | Réclamations non résolues, suivies par l'administration. |
| `messages_litige` | Échanges pendant un litige. |
| `demandes_service_client` | Demandes envoyées au service client. |
| `messages_service_client` | Messages d'une demande au service client. |
| `plans_abonnement` | Formules proposées aux propriétaires. |
| `abonnements` | Abonnement de chaque propriétaire. |
| `administration.administrateurs` | Comptes de l'équipe d'administration. |
| `administration.journal_administration` | Trace de toutes les actions des administrateurs, jamais modifiée ni supprimée. |

Chaque table et chaque colonne porte une description dans la base : elle est visible dans pgAdmin (propriétés de la table).

### Les scripts

| Fichier | Rôle |
|---|---|
| `00_role_et_base.sql` | Crée les comptes `immoconnect_app` et `immoconnect_admin`, puis la base `immoconnect`. |
| `01_tables.sql` | Crée les deux schémas, les 28 tables, les contraintes, les index et les déclencheurs. |
| `02_droits.sql` | Donne à chaque compte seulement les droits nécessaires. |
| `03_donnees_initiales.sql` | Ajoute les réglages, les 3 plans d'abonnement et le premier administrateur. |
| `04_verifier_installation.sql` | Affiche un bilan de l'installation. |
| `05_tests_contraintes.sql` | Passe 45 contrôles (opérations interdites, étanchéité, hachage) ; tout est annulé à la fin. |
| `installer_base.sql` | Lance les scripts 00 à 04 d'un seul coup. |

Le détail est dans `base/sql/LISEZMOI.md`.

---

## 7. Les échanges avec le serveur

Les applications et les back-ends échangent du **JSON** par **HTTP**. Les objets échangés sont des records Java du module `commun` (dossier `dto`), partagés par les deux côtés : un changement de format est donc vu dès la compilation.

Sauf mention « public », chaque requête doit porter le jeton de la session : `Authorization: Bearer <jeton>`.

### Back-end des propriétaires et des locataires (`/immoconnect/api`)

**État, comptes et sessions**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/etat` | État du serveur et de la base (public) |
| POST | `/comptes` | Inscription (public) |
| POST | `/comptes/verification` | Vérification du code (public) |
| POST | `/comptes/verification/renvoi` | Nouveau code de vérification (public) |
| POST | `/mot-de-passe/oubli` | Code pour un mot de passe oublié (public) |
| POST | `/mot-de-passe/nouveau` | Nouveau mot de passe avec le code (public) |
| POST | `/sessions` | Connexion (public) |
| DELETE | `/sessions` | Déconnexion |

**Mon compte**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/moi` | Profil |
| PUT | `/moi` | Modifier le profil |
| PUT | `/moi/mot-de-passe` | Changer le mot de passe |
| GET | `/moi/preferences` | Préférences |
| PUT | `/moi/preferences` | Modifier les préférences |
| GET | `/moi/resume` | Chiffres du tableau de bord |
| GET | `/moi/notifications` | Notifications |
| PUT | `/moi/notifications/{id}/lue` | Marquer une notification lue |
| PUT | `/moi/notifications/lues` | Tout marquer lu |
| POST | `/moi/suppression` | Supprimer son compte |

**Biens et logements** (propriétaire)

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/biens` | Mes biens |
| POST | `/biens` | Publier un bien |
| GET | `/biens/{id}` | Détail d'un bien |
| POST | `/biens/{id}/retrait` | Retirer un bien |
| POST | `/biens/{id}/publication` | Remettre un bien en ligne |
| POST | `/biens/{id}/logements` | Ajouter un logement |
| PUT | `/biens/logements/{id}` | Modifier un logement |
| GET | `/biens/logements` | Tous mes logements |
| POST | `/biens/{id}/photos` | Ajouter une photo |
| DELETE | `/biens/photos/{photo}` | Supprimer une photo |

**Invitations**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/invitations` | Codes créés (propriétaire) |
| POST | `/invitations` | Créer un code (propriétaire) |
| POST | `/invitations/{id}/annulation` | Annuler un code (propriétaire) |
| POST | `/invitations/{id}/confirmation` | Confirmer le locataire (propriétaire) |
| POST | `/invitations/{id}/refus` | Refuser le locataire (propriétaire) |
| GET | `/invitations/locataires` | Mes locataires (propriétaire) |
| POST | `/invitations/rejoindre` | Rejoindre un logement avec un code (locataire) |
| GET | `/invitations/mes-logements` | Mes logements (locataire) |

**Contrats, échéances, paiements et reçus**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/contrats` | Mes contrats |
| GET | `/contrats/{id}` | Détail d'un contrat |
| GET | `/contrats/{id}/pdf` | Contrat en PDF |
| POST | `/contrats` | Établir un contrat (propriétaire) |
| POST | `/contrats/{id}/acceptation` | Accepter (locataire) |
| POST | `/contrats/{id}/refus` | Refuser (locataire) |
| POST | `/contrats/{id}/resiliation` | Résilier (propriétaire) |
| GET | `/echeances` | Échéances (toutes, ou celles d'un contrat) |
| POST | `/paiements` | Payer un loyer ou une caution (locataire) |
| GET | `/paiements` | Mes paiements |
| GET | `/paiements/{id}` | Détail d'un paiement |
| GET | `/recus` | Mes reçus |
| GET | `/recus/{id}/pdf` | Reçu en PDF |
| GET | `/compte-reception` | Compte de réception (propriétaire) |
| PUT | `/compte-reception` | Enregistrer le compte de réception (propriétaire) |

**Abonnement**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/plans` | Plans proposés |
| GET | `/abonnement` | Mon abonnement (propriétaire) |
| POST | `/abonnement` | Souscrire à un plan (propriétaire) |

**Échanges**

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/conversations` | Mes conversations |
| GET | `/conversations/{id}/messages` | Messages d'une conversation |
| POST | `/conversations/{id}/messages` | Envoyer un message |
| GET | `/reclamations` | Réclamations |
| GET | `/reclamations/{id}` | Détail d'une réclamation |
| POST | `/reclamations` | Nouvelle réclamation (locataire) |
| PUT | `/reclamations/{id}/statut` | Changer le statut |
| GET | `/litiges` | Litiges |
| GET | `/litiges/{id}` | Détail d'un litige |
| POST | `/litiges` | Ouvrir un litige |
| POST | `/litiges/{id}/messages` | Écrire dans un litige |
| GET | `/pieces` | Mes pièces |
| POST | `/pieces` | Déposer une pièce |
| GET | `/service-client` | Mes demandes |
| GET | `/service-client/{id}` | Détail d'une demande |
| POST | `/service-client` | Nouvelle demande |
| POST | `/service-client/{id}/messages` | Écrire dans une demande |

### Back-end Administrateur (`/immoconnect-admin/api`)

| Méthode | Adresse | Rôle |
|---|---|---|
| GET | `/admin/etat` | État du serveur (public) |
| POST | `/admin/sessions` | Connexion (public) |
| DELETE | `/admin/sessions` | Déconnexion |
| GET | `/admin/moi` | Compte de l'administrateur |
| PUT | `/admin/moi/mot-de-passe` | Changer son mot de passe |
| GET | `/admin/tableau-de-bord` | Chiffres et activité récente |
| GET | `/admin/administrateurs` | Équipe d'administration |
| POST | `/admin/administrateurs` | Ajouter un administrateur |
| POST | `/admin/administrateurs/{id}/suspension` | Suspendre un administrateur |
| POST | `/admin/administrateurs/{id}/reactivation` | Réactiver un administrateur |
| POST | `/admin/administrateurs/{id}/mot-de-passe-provisoire` | Donner un mot de passe provisoire |
| GET | `/admin/utilisateurs` | Utilisateurs (filtres : rôle, statut, recherche) |
| GET | `/admin/utilisateurs/{id}` | Fiche d'un utilisateur |
| POST | `/admin/utilisateurs/{id}/suspension` | Suspendre |
| POST | `/admin/utilisateurs/{id}/reactivation` | Réactiver |
| POST | `/admin/utilisateurs/{id}/deverrouillage` | Déverrouiller |
| GET | `/admin/pieces` | Pièces à vérifier (ou toutes) |
| GET | `/admin/pieces/{id}` | Détail d'une pièce |
| GET | `/admin/pieces/{id}/fichier` | Fichier de la pièce |
| POST | `/admin/pieces/{id}/validation` | Vérifier la pièce |
| POST | `/admin/pieces/{id}/refus` | Refuser la pièce avec un motif |
| GET | `/admin/journal` | Journal d'activité (par page, filtre par action) |
| GET | `/admin/biens` | Tous les biens |
| GET | `/admin/contrats` | Tous les contrats |
| GET | `/admin/paiements` | Tous les paiements |
| GET | `/admin/abonnements` | Tous les abonnements |
| POST | `/admin/abonnements/{id}/suspension` | Suspendre un abonnement |
| POST | `/admin/abonnements/{id}/reactivation` | Rétablir un abonnement |
| GET | `/admin/plans` | Plans d'abonnement |
| POST | `/admin/plans` | Créer un plan |
| PUT | `/admin/plans/{id}` | Modifier un plan |
| GET | `/admin/litiges` | Tous les litiges |
| GET | `/admin/litiges/{id}` | Détail d'un litige |
| POST | `/admin/litiges/{id}/decision` | Décision de médiation |
| POST | `/admin/litiges/{id}/messages` | Message aux deux parties |
| GET | `/admin/service-client` | Demandes au service client |
| GET | `/admin/service-client/{id}` | Détail d'une demande |
| POST | `/admin/service-client/{id}/messages` | Répondre |
| POST | `/admin/service-client/{id}/cloture` | Clore la demande |
| GET | `/admin/securite` | Comptes verrouillés, connexions échouées, actions des administrateurs |
| GET | `/admin/parametres` | Réglages de la plateforme |
| PUT | `/admin/parametres/{cle}` | Modifier un réglage |

---

## 8. Sécurité

| Mesure | Détail |
|---|---|
| Aucun secret dans le dépôt | Les mots de passe des comptes de la base sont dans le coffre-fort chiffré de WildFly ; les clés des jetons sont des variables d'environnement du compte Windows. Le fichier `.gitignore` exclut les réglages locaux, les clés et les fichiers chiffrés. |
| Mots de passe | Hachés avec BCrypt (coût 12), jamais stockés ni journalisés en clair. |
| Verrouillage | Compte verrouillé 15 minutes après 5 connexions échouées. Le temps de réponse est le même, que le compte existe ou non. |
| Jetons | JWT signés, valables 8 heures (4 heures pour l'administration), une clé différente par back-end. Dans l'application, le jeton reste en mémoire et n'est jamais écrit sur le disque. |
| Contrôle d'accès | À chaque requête : jeton valide, rôle autorisé, puis appartenance des données (un propriétaire ne voit que ses biens, un locataire que ses logements). |
| Administration isolée | Back-end séparé, accessible seulement depuis l'ordinateur où il tourne ; compte de base séparé ; aucune inscription ne peut créer un administrateur. |
| Base de données | Droits colonne par colonne ; journaux impossibles à modifier ou à effacer ; 45 contrôles dans `05_tests_contraintes.sql`. |
| Fichiers déposés | JPG, PNG et PDF seulement, contrôlés sur leur contenu ; taille limitée ; rangés dans le dossier de données de WildFly (`standalone\data\immoconnect-fichiers`). |
| Erreurs | Messages neutres pour l'utilisateur, sans détail technique ; le détail va dans le journal du serveur. |
| Requêtes | Toujours paramétrées : aucune saisie n'est collée dans le texte d'une requête. |

L'emplacement de chaque secret est détaillé dans `serveur/LISEZMOI.md`.

---

## 9. Organisation du code

```
immoconnect/
├── pom.xml                     projet Maven parent (5 modules, versions communes)
├── commun/                     partagé par les serveurs et les applications
│   ├── dto/                    objets échangés (records Java)
│   ├── enums/                  statuts, rôles, types
│   └── erreurs/                catalogue des codes d'erreur
├── backend/                    back-end des propriétaires et des locataires → immoconnect.war
│   ├── api/                    ressources REST
│   ├── service/                règles de gestion, transactions
│   ├── entite/                 entités JPA
│   ├── securite/               jetons, rôles, hachage
│   ├── paiement/               passerelle Mobile Money (simulée)
│   ├── pdf/                    contrats, reçus et quittances en PDF
│   ├── fichiers/               photos et pièces déposées
│   ├── depot/                  requêtes sur les comptes et les codes
│   └── erreurs/                traduction des erreurs en réponses HTTP
├── backend-admin/              back-end Administrateur → immoconnect-admin.war
│   └── api/ service/ entite/ securite/ fichiers/ erreurs/
├── client/                     application des propriétaires et des locataires
│   ├── ecrans/compte/          accès : accueil, inscription, connexion
│   ├── ecrans/espace/          espaces Propriétaire et Locataire, écrans communs, visite
│   ├── services/               échanges avec le serveur, session, tâches de fond
│   ├── ui/                     kit graphique : gabarits, composants, icônes, thème
│   └── resources/              feuille de style, police Montserrat, images
├── admin/                      application de l'administration (réutilise le kit du client)
├── base/sql/                   création de la base, droits, données de départ, contrôles
├── serveur/                    installation de WildFly, changement de base, clés de l'équipe
├── bureau/                     icônes du bureau et du menu Démarrer
├── bruno/                      collection Bruno pour tester les échanges
├── installer_tout.ps1          installation complète d'un ordinateur
├── deployer.ps1, DEPLOYER.bat  construction et mise en service après une modification
└── README.md
```

Les dossiers `base/sql`, `serveur` et `bureau` contiennent chacun un `LISEZMOI.md` qui détaille leurs scripts.

---

## 10. Prérequis

Sur Windows 10 ou 11 :

1. **Java 25** (JDK). La variable `JAVA_HOME` doit pointer vers le dossier du JDK.
2. **Maven 3.9**, décompressé dans `C:\outils`, avec son dossier `bin` dans le `PATH`.
3. **PostgreSQL 18 et pgAdmin 4**.
4. **WildFly 42**, décompressé dans `C:\outils\wildfly-42`.
5. **Le pilote PostgreSQL JDBC** (`postgresql-42.x.x.jar`), copié dans `C:\outils`.

Pour vérifier, dans une nouvelle fenêtre PowerShell : `java -version` et `mvn -version`.

---

## 11. Installation

### Installation complète d'un ordinateur

1. Placer le projet dans `C:\IMMOConnect\immoconnect` (avec `git clone`, ou en décompressant l'archive dans `C:\IMMOConnect`).
2. Pour utiliser la base de l'équipe : demander en privé son adresse, les mots de passe des comptes `immoconnect_app` et `immoconnect_admin`, le fichier des clés et sa phrase de passe.
3. Dans PowerShell, depuis le dossier du projet :
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\installer_tout.ps1
   ```
   Choisir **1** pour la base de l'équipe, ou **2** pour une base sur cet ordinateur (le script demande alors les mots de passe des comptes et crée le premier administrateur).

Le script :
1. vérifie que les logiciels sont installés ;
2. prépare la base (choix 2) ;
3. démarre WildFly et l'installe (coffre-fort des mots de passe, clés des jetons, pilote, sources de données) ;
4. construit le projet et déploie les deux back-ends ;
5. met trois icônes sur le bureau et dans le menu Démarrer : **Serveur IMMOConnect**, **IMMOConnect** et **IMMOConnect Admin**.

### Créer la base de l'équipe (une seule fois)

1. Créer un projet « immoconnect » sur neon.com (PostgreSQL 18, région Europe).
2. Dans pgAdmin : **Register > Server** avec l'adresse et l'utilisateur donnés par Neon, et **SSL mode = require**.
3. Clic droit sur ce serveur > **PSQL Tool**, puis :
   ```
   \i 'C:/IMMOConnect/immoconnect/base/sql/installer_base.sql'
   ```
   Le script demande les mots de passe des deux comptes (choisir des mots de passe longs, de 16 caractères au moins) et crée le premier administrateur.
4. Installer son ordinateur avec `installer_tout.ps1` (choix 1), lancer une fois `serveur\exporter_cles.ps1`, puis transmettre en privé aux autres membres l'adresse, les deux mots de passe, le fichier des clés et sa phrase de passe.

---

## 12. Utilisation au quotidien

1. Double-clic sur **Serveur IMMOConnect** et attendre le message « started » (laisser la fenêtre ouverte).
2. Double-clic sur **IMMOConnect** ou **IMMOConnect Admin**.
3. Pour une première prise en main : se connecter à **IMMOConnect Admin** avec le compte créé à l'installation, puis créer dans **IMMOConnect** un compte propriétaire et un compte locataire, et suivre les parcours de la [section 3](#3-les-parcours-étape-par-étape).

---

## 13. Développement

### Construire et mettre en service

Après une modification du code ou un `git pull` : **double-clic sur `DEPLOYER.bat`**.

Le script démarre WildFly s'il est arrêté, construit le projet (`mvn clean install`), déploie les deux back-ends, attend qu'ils répondent, puis recrée les applications du bureau. La base, ses données et la configuration du serveur ne sont pas touchées.

Pour vérifier que les back-ends répondent, ouvrir dans un navigateur :
- `http://localhost:8080/immoconnect/api/etat`
- `http://localhost:8080/immoconnect-admin/api/admin/etat`

Les deux doivent afficher `"baseDisponible":true`.

### Lancer les applications depuis Maven ou IntelliJ IDEA

Ouvrir le dossier du projet dans IntelliJ IDEA (File > Open, le dossier qui contient `pom.xml`) : les cinq modules Maven sont reconnus.

```powershell
mvn clean install
mvn -pl client javafx:run      # propriétaires et locataires
mvn -pl admin javafx:run       # administration (sur l'ordinateur du serveur)
```

L'application `client` utilise par défaut le serveur de l'ordinateur (`localhost`). Une autre adresse peut être choisie sur l'écran de démarrage (« Changer l'adresse du serveur ») ou dans `client/immoconnect.properties` (copie de `client/immoconnect.properties.exemple`).

### Tester les échanges avec Bruno

Ouvrir le dossier `bruno` dans [Bruno](https://www.usebruno.com), choisir l'environnement `local`, renseigner `motDePasse`, `adminTelephone` et `adminMotDePasse`, puis lancer le dossier `comptes-et-sessions` : inscription, vérification, connexion, profil, notifications, séparation des deux back-ends, équipe d'administration.

### Contrôler la base

Dans pgAdmin, clic droit sur la base `immoconnect` > **PSQL Tool** :
```
\i 'C:/IMMOConnect/immoconnect/base/sql/04_verifier_installation.sql'
\i 'C:/IMMOConnect/immoconnect/base/sql/05_tests_contraintes.sql'
```
Le premier affiche un bilan. Le second passe 45 contrôles et annule tout à la fin : la base reste intacte.

### Conventions du code

- Le code, les noms et les messages sont en français.
- Les objets échangés sont des records Java du module `commun`.
- Chaque ressource REST correspond à une adresse ; les règles de gestion sont dans les services.
- Les couleurs et les tailles sont uniquement dans la feuille de style.
- Toute action qui engage l'utilisateur passe par une fenêtre de confirmation.

---

## 14. Dépannage

| Problème | Solution |
|---|---|
| « Chemin d'accès trop long » à la décompression | Décompresser directement dans `C:\IMMOConnect`. |
| `mvn` ou `java` introuvable | Ouvrir une nouvelle fenêtre PowerShell après avoir réglé `PATH` et `JAVA_HOME`. |
| L'installation de PostgreSQL échoue à l'initialisation | Relancer l'installation et choisir la locale `C`. |
| L'application affiche « Connexion impossible » | Démarrer **Serveur IMMOConnect** et attendre « started ». |
| Un écran affiche « Un problème est survenu » | Lire la fin du journal de WildFly : `C:\outils\wildfly-42\standalone\log\server.log`. |
| Mot de passe administrateur oublié | Un autre administrateur donne un mot de passe provisoire depuis **Équipe d'administration**. |
