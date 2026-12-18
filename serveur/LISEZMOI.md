# Le serveur d'IMMOConnect

Chaque membre de l'équipe fait tourner **son propre serveur WildFly**, sur son ordinateur. Ce serveur contient **deux back-ends séparés**, branchés sur **la base de l'équipe** : une seule base PostgreSQL, en ligne, divisée en deux compartiments étanches. Chacun se connecte avec sa propre connexion Internet, et tout le monde voit les mêmes données.

| Élément | Back-end des propriétaires et des locataires | Back-end Administrateur |
|---|---|---|
| Fichier | `immoconnect.war` (module `backend`) | `immoconnect-admin.war` (module `backend-admin`) |
| Adresse | `http://localhost:8080/immoconnect/api` | `http://localhost:8080/immoconnect-admin/api` |
| Qui peut l'appeler | Les applications de cet ordinateur | Seulement cet ordinateur ; refuse tout ce qui passe par un relais |
| Source de données WildFly | `ImmoConnectDS` | `ImmoConnectAdminDS` |
| Compte de la base | `immoconnect_app` : compartiment `immoconnect` seulement | `immoconnect_admin` : lit tout, ne modifie que ce qui relève de l'administration |
| Clé des jetons | `IMMOCONNECT_CLE_JETON` | `IMMOCONNECT_CLE_JETON_ADMIN` |

Un jeton de l'un n'est jamais accepté par l'autre. Chaque action des propriétaires et des locataires est inscrite au journal d'activité de la base de l'équipe ; chaque action d'un administrateur, au journal d'administration. Ni l'un ni l'autre ne peut être modifié ou effacé. Le tableau de bord de l'application Administrateur lit cette base : il montre les actions de toute l'équipe et se met à jour tout seul toutes les 15 secondes.

## Les scripts de ce dossier

| Script | Quand | Ce qu'il fait |
|---|---|---|
| `installer_serveur.ps1` | Une fois par ordinateur (lancé aussi par `installer_tout.ps1`) | Clés secrètes de l'équipe, coffre-fort de WildFly, pilote, deux sources de données branchées sur la base choisie, test |
| `changer_de_base.ps1` | Quand on veut | Passe de la base de l'équipe (en ligne) à la base de cet ordinateur (entraînement sans Internet), ou l'inverse |
| `exporter_cles.ps1` | Une fois, par le premier membre | Met les trois clés dans un fichier chiffré à donner en privé aux autres membres |

## Les deux bases possibles

| | Base de l'équipe (normal) | Base de cet ordinateur (entraînement) |
|---|---|---|
| Où | En ligne, chez Neon (PostgreSQL 18, gratuit), gérée avec pgAdmin | PostgreSQL de cet ordinateur |
| Internet | Nécessaire, avec n'importe quelle connexion | Pas nécessaire |
| Ce qu'on voit | Les tests de toute l'équipe, sans jamais repartir de zéro | Seulement les tests faits sur cet ordinateur |
| Adresse dans WildFly | `jdbc:postgresql://ep-xxxx.eu-central-1.aws.neon.tech/immoconnect?sslmode=require` | `jdbc:postgresql://localhost:5432/immoconnect` |

Les tests faits sur la base de cet ordinateur ne rejoignent pas la base de l'équipe : mélanger deux histoires après coup abîmerait les données.

## Où sont les secrets

| Secret | Où il est rangé |
|---|---|
| Accès au compte Neon et mot de passe du propriétaire de la base de l'équipe | Le membre qui a créé la base ; gestionnaire de mots de passe de l'équipe |
| Mots de passe de `immoconnect_app` et `immoconnect_admin` | Donnés en privé aux membres ; rangés sur chaque ordinateur dans le coffre-fort chiffré de WildFly (`immoconnect-coffre.cs`) |
| Clés des jetons et clé des messages | Variables d'environnement du compte Windows de chaque membre ; les mêmes pour tous, transmises par `cles_immoconnect.chiffre` (illisible sans sa phrase de passe) |
| Mots de passe des administrateurs et des utilisateurs | Dans la base, hachés avec BCrypt (impossibles à relire) |

Rien de tout cela n'est dans le code ni dans Git (`*.chiffre` est exclu). Les applications du bureau ne contiennent aucun secret.

## Installer son serveur

Le plus simple : `installer_tout.ps1` à la racine du projet (une seule commande, avec les icônes du bureau).
Étape par étape :
1. Démarrer WildFly dans une fenêtre : `C:\outils\wildfly-42\bin\standalone.bat`.
2. Dans une autre fenêtre : `powershell -ExecutionPolicy Bypass -File .\serveur\installer_serveur.ps1`. Choisir la base de l'équipe, donner son adresse, les deux mots de passe et le fichier des clés.
3. Arrêter WildFly, le redémarrer dans une nouvelle fenêtre (pour qu'il lise les clés).
4. Double-clic sur `DEPLOYER.bat` (à la racine du projet) : construction, déploiement des deux back-ends et icônes du bureau.
