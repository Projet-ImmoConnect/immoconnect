package ci.immoconnect.admin;

import ci.immoconnect.client.services.ServiceException;
import ci.immoconnect.client.services.Session;
import ci.immoconnect.client.services.Taches;
import ci.immoconnect.client.ui.Composants.Statut;
import ci.immoconnect.client.ui.Composants.TypeBouton;
import ci.immoconnect.client.ui.Composants;
import ci.immoconnect.client.ui.EcranDemarrage;
import ci.immoconnect.client.ui.Espace;
import ci.immoconnect.client.ui.FenetreConfirmation;
import ci.immoconnect.client.ui.Formats;
import ci.immoconnect.client.ui.Gabarit;
import ci.immoconnect.client.ui.GabaritConnexion;
import ci.immoconnect.client.ui.Theme;
import ci.immoconnect.commun.dto.Etat;
import ci.immoconnect.commun.dto.LigneJournal;
import ci.immoconnect.commun.dto.MembreEquipe;
import ci.immoconnect.commun.dto.MotDePasseProvisoire;
import ci.immoconnect.commun.dto.ProfilAdministrateur;
import ci.immoconnect.commun.dto.TableauDeBord;
import ci.immoconnect.commun.enums.StatutAdministrateur;
import ci.immoconnect.commun.erreurs.CodeErreur;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AdminApplication extends Application {
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final ZoneId ABIDJAN = ZoneId.of("Africa/Abidjan");
    private Scene scene;
    private ProfilAdministrateur profil;
    private Timeline actualisation;

    @Override
    public void start(Stage stage) {
        ServiceAdministration.configurer();
        Theme.chargerPolices();
        scene = new Scene(new StackPane(), 1280, 720);
        Theme.appliquer(scene);
        stage.setTitle("IMMOConnect · Administration");
        stage.getIcons().add(Theme.image("icone-application.png"));
        stage.setMinWidth(1280);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
        demarrer();
    }

    @Override
    public void stop() {
        arreterActualisation();
        try { ServiceAdministration.deconnecter(); } catch (RuntimeException ignoree) { }
    }

    private void afficher(Parent racine) { scene.setRoot(racine); }

    private void demarrer() {
        EcranDemarrage ecran = new EcranDemarrage();
        afficher(ecran);
        Taches.lancer(ServiceAdministration::etat,
                (Etat e) -> {
                    if (e.baseDisponible()) connexion();
                    else ecran.echec("La base de données ne répond pas. Vérifiez que PostgreSQL est démarré, puis réessayez.", this::demarrer);
                },
                ex -> ecran.echec(ex.est(CodeErreur.ACCES_REFUSE)
                        ? "L’application Administrateur ne fonctionne que sur l’ordinateur où tourne son serveur WildFly."
                        : ex.getMessage(), this::demarrer));
    }

    private void connexion() {
        arreterActualisation();
        TextField identifiant = new TextField();
        identifiant.setPromptText("07 00 00 00 00");
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("••••••••");
        VBox cId = Composants.champ("Identifiant", identifiant, "user", "Le numéro de téléphone de votre compte administrateur");
        VBox cMdp = Composants.champ("Mot de passe", motDePasse, "lock", null);
        Label erreur = ligneErreur();
        Button connecter = large(Composants.bouton("Se connecter", TypeBouton.PRINCIPAL));
        connecter.setOnAction(e -> {
            cacher(erreur);
            String tel = chiffres(identifiant.getText());
            connecter.setDisable(true);
            Taches.lancer(() -> ServiceAdministration.connecter(tel, motDePasse.getText()),
                    (ProfilAdministrateur p) -> {
                        profil = p;
                        if (p.doitChangerMotDePasse()) premierMotDePasse(motDePasse.getText());
                        else tableauDeBord();
                    },
                    (ServiceException ex) -> { connecter.setDisable(false); montrer(erreur, ex.getMessage()); });
        });
        motDePasse.setOnAction(e -> connecter.fire());
        afficher(gabaritConnexion(formulaire(Composants.titre("Administration", "Accès réservé à l'équipe IMMOConnect."),
                cId, cMdp, erreur, connecter)));
    }

    private void premierMotDePasse(String provisoire) {
        PasswordField nouveau = new PasswordField();
        PasswordField confirmation = new PasswordField();
        VBox cNouveau = Composants.champ("Nouveau mot de passe", nouveau, "lock", "10 caractères au moins, avec une lettre et un chiffre");
        VBox cConf = Composants.champ("Confirmer le mot de passe", confirmation, "lock", null);
        Label erreur = ligneErreur();
        Button valider = large(Composants.bouton("Enregistrer mon mot de passe", TypeBouton.PRINCIPAL));
        valider.setOnAction(e -> {
            cacher(erreur);
            Composants.effacerErreur(cNouveau);
            Composants.effacerErreur(cConf);
            if (!motDePasseValide(nouveau.getText())) { Composants.afficherErreur(cNouveau, "10 caractères au moins, avec une lettre et un chiffre."); return; }
            if (!nouveau.getText().equals(confirmation.getText())) { Composants.afficherErreur(cConf, "Les deux mots de passe ne sont pas identiques."); return; }
            valider.setDisable(true);
            Taches.lancer(() -> ServiceAdministration.changerMotDePasse(provisoire, nouveau.getText()),
                    (ProfilAdministrateur p) -> { profil = p; tableauDeBord(); },
                    (ServiceException ex) -> { valider.setDisable(false); montrer(erreur, ex.getMessage()); });
        });
        afficher(gabaritConnexion(formulaire(
                Composants.titre("Choisissez votre mot de passe", "Votre compte a été créé avec un mot de passe provisoire. Remplacez-le pour continuer."),
                cNouveau, cConf, erreur, valider)));
    }

    private void tableauDeBord() {
        Gabarit g = new Gabarit(Espace.ADMINISTRATEUR, initiales());
        g.getNavigation().setSurChoix(libelle -> {
            g.getNavigation().setActif(libelle);
            arreterActualisation();
            switch (libelle) {
                case "Tableau de bord" -> { chargerTableau(g); demarrerActualisation(g); }
                case "Plus" -> g.afficherEcran(plus(g));
                case "Utilisateurs" -> gestion(g).utilisateurs();
                case "Pièces" -> gestion(g).pieces();
                case "Journal" -> gestion(g).journal();
                default -> g.afficherEcran(plus(g));
            }
        });
        g.getNavigation().setActif("Tableau de bord");
        afficher(g);
        chargerTableau(g);
        demarrerActualisation(g);
    }

    private EcransGestion gestion(Gabarit g) { return new EcransGestion(g, this::connexion, () -> chargerEquipe(g)); }

    private void demarrerActualisation(Gabarit g) {
        arreterActualisation();
        actualisation = new Timeline(new KeyFrame(Duration.seconds(15), e -> Taches.lancer(ServiceAdministration::tableau,
                (TableauDeBord t) -> g.afficherEcran(ecranTableau(t)),
                ex -> { if (!Session.ouverte()) connexion(); })));
        actualisation.setCycleCount(Timeline.INDEFINITE);
        actualisation.play();
    }

    private void arreterActualisation() {
        if (actualisation != null) { actualisation.stop(); actualisation = null; }
    }

    private void chargerTableau(Gabarit g) {
        Taches.lancer(ServiceAdministration::tableau,
                (TableauDeBord t) -> g.afficherEcran(ecranTableau(t)),
                ex -> erreurChargement(g, "Tableau de bord", ex, () -> chargerTableau(g)));
    }

    private void erreurChargement(Gabarit g, String titre, ServiceException ex, Runnable reessayer) {
        if (!Session.ouverte()) { connexion(); return; }
        Button b = Composants.bouton("Réessayer", TypeBouton.PRINCIPAL);
        b.setOnAction(e -> reessayer.run());
        g.afficherEcran(new VBox(24, Composants.titre(titre), Composants.etatVide("alert", "Chargement impossible", ex.getMessage(), b)));
    }

    private Parent ecranTableau(TableauDeBord t) {
        boolean vide = t.utilisateurs() == 0;
        VBox titre = vide
                ? Composants.titre("Tableau de bord", "Plateforme prête. Les chiffres se rempliront dès la première inscription et garderont tout l’historique.")
                : Composants.titre("Tableau de bord", "Chiffres cumulés depuis le lancement de la plateforme · actualisé toutes les 15 secondes.");
        HBox chiffres = new HBox(18,
                stat("Utilisateurs", t.utilisateurs(), "users",
                        vide ? "aucun inscrit" : t.proprietaires() + " propriétaires · " + t.locataires() + " locataires"),
                stat("Pièces à vérifier", t.piecesAVerifier(), "filecheck", null),
                stat("Litiges ouverts", t.litigesOuverts(), "alert", null),
                stat("Abonnements actifs", t.abonnementsActifs(), "star", null));

        VBox activite;
        if (t.activiteRecente() == null || t.activiteRecente().isEmpty()) {
            activite = Composants.etatVide("list", "Aucune activité pour le moment",
                    "Les inscriptions et les actions des propriétaires et des locataires apparaîtront ici, dans l’ordre où elles se produisent.", null);
        } else {
            List<LigneJournal> lignes = t.activiteRecente();
            HBox[] h = new HBox[lignes.size()];
            for (int i = 0; i < h.length; i++) {
                LigneJournal l = lignes.get(i);
                h[i] = Composants.ligneListe("clock", libelleAction(l.action()), l.utilisateur() == null ? "Système" : l.utilisateur(),
                        Composants.legende(l.dateHeure().atZoneSameInstant(ABIDJAN).format(HEURE)));
            }
            activite = Composants.liste(h);
        }
        VBox gauche = new VBox(12, Composants.titreSection("Activité récente"), activite);
        gauche.setPrefWidth(760);
        HBox.setHgrow(gauche, Priority.ALWAYS);
        VBox droite = new VBox(12, Composants.titreSection("À traiter"), Composants.liste(
                Composants.ligneListe("filecheck", "Pièces à vérifier", null, Composants.badge(String.valueOf(t.piecesAVerifier()), Statut.INFO)),
                Composants.ligneListe("alert", "Litiges ouverts", null, Composants.badge(String.valueOf(t.litigesOuverts()), Statut.INFO)),
                Composants.ligneListe("help", "Demandes au service client", null, Composants.badge(String.valueOf(t.demandesServiceClient()), Statut.INFO))));
        droite.setPrefWidth(420);
        return new VBox(36, titre, chiffres, new HBox(36, gauche, droite));
    }

    private static VBox stat(String libelle, long valeur, String icone, String sous) {
        VBox v = Composants.statistique(libelle, String.valueOf(valeur), icone, sous, null);
        v.setPrefWidth(290);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    private static String libelleAction(String action) {
        return switch (action) {
            case "INSCRIPTION" -> "Nouvelle inscription";
            case "COMPTE_VERIFIE" -> "Téléphone vérifié";
            case "CONNEXION" -> "Connexion";
            case "CONNEXION_ECHOUEE" -> "Connexion échouée";
            case "CONNEXION_BLOQUEE" -> "Compte verrouillé (trop d’essais)";
            case "DECONNEXION" -> "Déconnexion";
            case "MOT_DE_PASSE_CHANGE" -> "Mot de passe changé";
            case "MOT_DE_PASSE_REINITIALISE" -> "Mot de passe réinitialisé";
            case "PROFIL_MODIFIE" -> "Profil modifié";
            default -> EcransGestion.libelleAction(action);
        };
    }

    private Parent plus(Gabarit g) {
        VBox infos = Composants.lignesInfos(180, new Object[][] {
                {"Administrateur", profil.prenom() + " " + profil.nom()},
                {"Téléphone", Formats.telephone(profil.telephone())}});
        Button equipe = Composants.bouton("Équipe d’administration", TypeBouton.SECONDAIRE, "users");
        equipe.setOnAction(e -> chargerEquipe(g));
        Button motDePasse = Composants.bouton("Changer mon mot de passe", TypeBouton.SECONDAIRE, "lock");
        motDePasse.setOnAction(e -> g.afficherEcran(changerMotDePasse(g)));
        Button deconnexion = Composants.bouton("Me déconnecter", TypeBouton.DANGER_CONTOUR, "logout");
        deconnexion.setOnAction(e -> {
            FenetreConfirmation f = new FenetreConfirmation("Se déconnecter ?").boutonConfirmer("Me déconnecter", "logout");
            f.surConfirmer(() -> { f.fermer(); Taches.lancer(ServiceAdministration::deconnecter, this::connexion, ex -> connexion()); });
            f.surModifier(f::fermer);
            g.confirmer(f);
        });
        VBox carte = new VBox(16, Composants.titreSection("Mon compte"), infos);
        carte.getStyleClass().add("carte");
        carte.setMaxWidth(760);
        equipe.setMaxWidth(Double.MAX_VALUE);
        motDePasse.setMaxWidth(Double.MAX_VALUE);
        VBox compte = new VBox(18, carte, new VBox(12, equipe, motDePasse), deconnexion);
        compte.setPrefWidth(560);
        VBox rubriques = gestion(g).rubriques();
        rubriques.setPrefWidth(620);
        HBox.setHgrow(rubriques, Priority.ALWAYS);
        return new VBox(24, Composants.titre("Plus", "Toutes les rubriques de l’administration, votre compte et l’équipe."), new HBox(28, rubriques, compte));
    }

    private Parent changerMotDePasse(Gabarit g) {
        PasswordField ancien = new PasswordField();
        PasswordField nouveau = new PasswordField();
        VBox cAncien = Composants.champ("Mot de passe actuel", ancien, "lock", null);
        VBox cNouveau = Composants.champ("Nouveau mot de passe", nouveau, "lock", "10 caractères au moins, avec une lettre et un chiffre");
        Label erreur = ligneErreur();
        Button enregistrer = Composants.bouton("Enregistrer", TypeBouton.PRINCIPAL);
        Button retour = Composants.bouton("Retour", TypeBouton.SECONDAIRE);
        retour.setOnAction(e -> g.afficherEcran(plus(g)));
        enregistrer.setOnAction(e -> {
            cacher(erreur);
            Composants.effacerErreur(cNouveau);
            if (!motDePasseValide(nouveau.getText())) { Composants.afficherErreur(cNouveau, "10 caractères au moins, avec une lettre et un chiffre."); return; }
            enregistrer.setDisable(true);
            Taches.lancer(() -> ServiceAdministration.changerMotDePasse(ancien.getText(), nouveau.getText()),
                    (ProfilAdministrateur p) -> {
                        profil = p;
                        VBox ecran = (VBox) plus(g);
                        ecran.getChildren().add(1, Composants.bandeau("Votre mot de passe a été changé.", false));
                        g.afficherEcran(ecran);
                    },
                    (ServiceException ex) -> { enregistrer.setDisable(false); montrer(erreur, ex.getMessage()); });
        });
        VBox form = formulaire(cAncien, cNouveau, erreur);
        return new VBox(24, Composants.titre("Changer mon mot de passe"), form, Composants.piedEcran(retour, enregistrer));
    }

    private void chargerEquipe(Gabarit g) {
        Taches.lancer(ServiceAdministration::equipe,
                (List<MembreEquipe> liste) -> g.afficherEcran(ecranEquipe(g, liste)),
                ex -> erreurChargement(g, "Équipe d’administration", ex, () -> chargerEquipe(g)));
    }

    private Parent ecranEquipe(Gabarit g, List<MembreEquipe> membres) {
        Button ajouter = Composants.bouton("Ajouter un administrateur", TypeBouton.PRINCIPAL, "plus");
        ajouter.setOnAction(e -> g.afficherEcran(nouvelAdministrateur(g)));
        HBox[] lignes = new HBox[membres.size()];
        for (int i = 0; i < lignes.length; i++) {
            MembreEquipe m = membres.get(i);
            String sous = Formats.telephone(m.telephone())
                    + (m.derniereConnexion() == null ? " · jamais connecté" : " · dernière connexion le " + m.derniereConnexion().atZoneSameInstant(ABIDJAN).format(HEURE))
                    + (m.creePar() == null ? " · premier administrateur" : " · ajouté par " + m.creePar());
            HBox droite = new HBox(10);
            droite.setAlignment(Pos.CENTER_RIGHT);
            if (m.moi()) droite.getChildren().add(Composants.badge("Vous", Statut.INFO));
            else if (m.statut() == StatutAdministrateur.SUSPENDU) droite.getChildren().add(Composants.badge("Suspendu", Statut.REFUS));
            else if (m.motDePasseProvisoire()) droite.getChildren().add(Composants.badge("Mot de passe provisoire", Statut.ATTENTE));
            else droite.getChildren().add(Composants.badge("Actif", Statut.PAYE));
            if (!m.moi()) droite.getChildren().addAll(actionsMembre(g, m));
            lignes[i] = Composants.ligneListe("user", m.prenom() + " " + m.nom(), sous, droite);
        }
        return new VBox(24, Composants.barreTitre("Équipe d’administration", ajouter),
                Composants.texte("Seuls les administrateurs peuvent créer d’autres administrateurs. Aucune inscription ne peut créer un tel compte."),
                Composants.liste(lignes));
    }

    private Node[] actionsMembre(Gabarit g, MembreEquipe m) {
        boolean suspendu = m.statut() == StatutAdministrateur.SUSPENDU;
        Button statut = Composants.bouton(suspendu ? "Réactiver" : "Suspendre", suspendu ? TypeBouton.SECONDAIRE : TypeBouton.DANGER_CONTOUR);
        statut.setOnAction(e -> {
            FenetreConfirmation f = new FenetreConfirmation(suspendu ? "Réactiver ce compte ?" : "Suspendre ce compte ?")
                    .ajouterLigne("Administrateur", m.prenom() + " " + m.nom())
                    .ajouterLigne("Téléphone", Formats.telephone(m.telephone()))
                    .boutonConfirmer(suspendu ? "Réactiver" : "Suspendre", suspendu ? "check" : "alert");
            if (!suspendu) f.avertissement("Cette personne ne pourra plus se connecter tant que son compte sera suspendu.");
            f.surConfirmer(() -> {
                f.fermer();
                Taches.lancer(() -> { if (suspendu) ServiceAdministration.reactiver(m.id()); else ServiceAdministration.suspendre(m.id()); },
                        () -> chargerEquipe(g), ex -> erreurChargement(g, "Équipe d’administration", ex, () -> chargerEquipe(g)));
            });
            f.surModifier(f::fermer);
            g.confirmer(f);
        });
        Button provisoire = Composants.bouton("Nouveau mot de passe", TypeBouton.SECONDAIRE, "lock");
        provisoire.setOnAction(e -> {
            FenetreConfirmation f = new FenetreConfirmation("Donner un nouveau mot de passe provisoire ?")
                    .ajouterLigne("Administrateur", m.prenom() + " " + m.nom())
                    .avertissement("L’ancien mot de passe ne marchera plus. La personne devra choisir le sien à sa prochaine connexion.")
                    .boutonConfirmer("Générer", "lock");
            f.surConfirmer(() -> {
                f.fermer();
                Taches.lancer(() -> ServiceAdministration.nouveauProvisoire(m.id()),
                        (MotDePasseProvisoire p) -> montrerProvisoire(g, m.prenom() + " " + m.nom(), m.telephone(), p),
                        ex -> erreurChargement(g, "Équipe d’administration", ex, () -> chargerEquipe(g)));
            });
            f.surModifier(f::fermer);
            g.confirmer(f);
        });
        return new Node[] {statut, provisoire};
    }

    private Parent nouvelAdministrateur(Gabarit g) {
        TextField telephone = new TextField();
        telephone.setPromptText("07 00 00 00 00");
        TextField prenom = new TextField();
        TextField nom = new TextField();
        VBox cTel = Composants.champ("Téléphone", telephone, "phone", "Il servira d’identifiant de connexion");
        VBox cPrenom = Composants.champ("Prénom", prenom, "user", null);
        VBox cNom = Composants.champ("Nom", nom, "user", null);
        Label erreur = ligneErreur();
        Button creer = Composants.bouton("Créer le compte", TypeBouton.PRINCIPAL, "plus");
        Button retour = Composants.bouton("Retour", TypeBouton.SECONDAIRE);
        retour.setOnAction(e -> chargerEquipe(g));
        creer.setOnAction(e -> {
            cacher(erreur);
            for (VBox c : new VBox[] {cTel, cPrenom, cNom}) Composants.effacerErreur(c);
            if (!Formats.telephoneValide(telephone.getText())) { Composants.afficherErreur(cTel, "Numéro à 10 chiffres, par exemple 07 00 00 00 00."); return; }
            if (prenom.getText().isBlank()) { Composants.afficherErreur(cPrenom, "Saisissez le prénom."); return; }
            if (nom.getText().isBlank()) { Composants.afficherErreur(cNom, "Saisissez le nom."); return; }
            String tel = chiffres(telephone.getText());
            FenetreConfirmation f = new FenetreConfirmation("Créer ce compte administrateur ?")
                    .ajouterLigne("Prénom et nom", prenom.getText().trim() + " " + nom.getText().trim())
                    .ajouterLigne("Téléphone", Formats.telephone(tel))
                    .avertissement("Ce compte pourra voir toute l’activité de la plateforme. Un mot de passe provisoire sera affiché une seule fois.")
                    .boutonConfirmer("Créer le compte", "check");
            f.surConfirmer(() -> {
                f.fermer();
                creer.setDisable(true);
                Taches.lancer(() -> ServiceAdministration.creerAdministrateur(tel, nom.getText().trim(), prenom.getText().trim()),
                        (MotDePasseProvisoire p) -> montrerProvisoire(g, prenom.getText().trim() + " " + nom.getText().trim(), tel, p),
                        (ServiceException ex) -> {
                            creer.setDisable(false);
                            if ("telephone".equals(ex.champ())) Composants.afficherErreur(cTel, ex.getMessage());
                            else montrer(erreur, ex.getMessage());
                        });
            });
            f.surModifier(f::fermer);
            g.confirmer(f);
        });
        return new VBox(24, Composants.titre("Ajouter un administrateur", "Le nouveau membre recevra un mot de passe provisoire, à changer à sa première connexion."),
                formulaire(cTel, cPrenom, cNom, erreur), Composants.piedEcran(retour, creer));
    }

    private void montrerProvisoire(Gabarit g, String nomComplet, String telephone, MotDePasseProvisoire p) {
        FenetreConfirmation f = new FenetreConfirmation("Mot de passe provisoire")
                .ajouterLigne("Administrateur", nomComplet)
                .ajouterLigne("Identifiant", Formats.telephone(telephone))
                .ajouterLigne("Mot de passe provisoire", p.motDePasse())
                .avertissement("Transmettez-le de vive voix. Il ne sera plus jamais affiché ; la personne devra le changer à sa première connexion.")
                .boutonConfirmer("C’est noté", "check");
        f.surConfirmer(() -> { f.fermer(); chargerEquipe(g); });
        f.surModifier(() -> { f.fermer(); chargerEquipe(g); });
        g.confirmer(f);
    }

    private static GabaritConnexion gabaritConnexion(VBox formulaire) {
        return new GabaritConnexion(formulaire,
                new String[] {"Administrez la plateforme", "en toute", "sécurité."},
                new String[][] {{"users", "Comptes des propriétaires et des locataires"},
                                {"filecheck", "Pièces à examiner et badges"},
                                {"shield", "Journal d’activité et sécurité"}});
    }

    private static VBox formulaire(Node... blocs) {
        VBox v = new VBox(blocs);
        v.getStyleClass().add("formulaire");
        v.setAlignment(Pos.CENTER_LEFT);
        return v;
    }

    private static Button large(Button b) {
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    private static Label ligneErreur() {
        Label l = new Label();
        l.getStyleClass().add("message-erreur");
        l.setWrapText(true);
        cacher(l);
        return l;
    }

    private static void montrer(Label l, String texte) {
        l.setText(texte);
        l.setVisible(true);
        l.setManaged(true);
    }

    private static void cacher(Label l) {
        l.setVisible(false);
        l.setManaged(false);
    }

    private String initiales() {
        if (profil == null) return "?";
        String p = profil.prenom() == null || profil.prenom().isBlank() ? "" : profil.prenom().substring(0, 1);
        String n = profil.nom() == null || profil.nom().isBlank() ? "" : profil.nom().substring(0, 1);
        return (p + n).toUpperCase();
    }

    private static boolean motDePasseValide(String m) {
        return m != null && m.length() >= 10 && m.matches(".*\\p{L}.*") && m.matches(".*\\d.*");
    }

    private static String chiffres(String s) { return s == null ? "" : s.replaceAll("\\D", ""); }

    public static void main(String[] args) {
        launch(args);
    }
}
