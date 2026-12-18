# Les applications sur le bureau

`creer_applications_bureau.ps1` met trois icônes sur le bureau et dans le menu Démarrer (dossier IMMOConnect) :

| Icône | Ce qu'elle ouvre |
|---|---|
| Serveur IMMOConnect | Le serveur WildFly de cet ordinateur (fenêtre à laisser ouverte) |
| IMMOConnect | L'application des propriétaires et des locataires |
| IMMOConnect Admin | L'application de l'administrateur, avec le tableau de bord |

Il est lancé automatiquement par `installer_tout.ps1` et par `DEPLOYER.bat`. Pour le lancer seul :
`powershell -ExecutionPolicy Bypass -File .\bureau\creer_applications_bureau.ps1`

Les applications sont copiées dans `%LOCALAPPDATA%\IMMOConnect`. Elles ne contiennent aucun mot de passe ni aucune clé. Elles se connectent au serveur de cet ordinateur, lui-même branché sur la base de l'équipe en ligne (ou sur la base de cet ordinateur, pour s'entraîner sans Internet).
